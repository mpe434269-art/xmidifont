/*
 * libxmaster.so - masterizacion final del StyleGrooveMidi's.
 *
 * El motor (libxsynth.so) entrega el audio ya mezclado a OpenSL ES con
 *     (*bq)->Enqueue(bq, buffer, frames*4)        (PCM s16 estereo, 44100 Hz)
 * donde `bq` se guarda en una variable global del motor. Esta libreria localiza esa variable, y sustituye la entrada
 * Enqueue de la tabla de funciones del buffer-queue por una funcion propia que procesa el buffer (EQ + imagen estereo + compresor +
 * limitador de xmaster.h) y despues llama a la original. Los ajustes de mezcla llegan por XMaster.setParams(). Si algo no coincide con la version esperada del motor, no se toca nada.
 */
#include <stdint.h>
#include <stddef.h>
#include "xmaster.h"

typedef struct { const char *dli_fname; void *dli_fbase; const char *dli_sname; void *dli_saddr; } xm_dlinfo;
int mprotect(void *addr, size_t len, int prot);
void *dlopen(const char *name, int flags);
void *dlsym(void *h, const char *name);
int dladdr(const void *addr, xm_dlinfo *info);

/* Offsets dentro de libxsynth.so (arm64) de la version incluida en la app. */
#define XS_OFF_CREATE_ENGINE 0xb374UL
#define XS_OFF_CREATE_PLAYER 0xb4e0UL
#define XS_OFF_ADAPT         0x8050UL   /* saAdapt */
#define XS_OFF_BQ_ITF        0x1a168UL  /* variable global SLAndroidSimpleBufferQueueItf */

typedef uint32_t (*xm_enqueue_fn)(void *self, const void *buf, uint32_t size);

static xm_enqueue_fn g_orig = 0;
static volatile int g_enabled = 1;
static xm_state g_st;
/* ajustes de mezcla pedidos desde Java: se empaquetan en un entero y los aplica el hilo de audio (sin cerrojos).
 * bits: 0-3 eq, 4-7 ancho, 8-11 compresor, 12-15 reverb, 16 clasico, 20 = hay algo pendiente */
static volatile int g_pending = 0;

static uint32_t xm_enqueue_hook(void *self, const void *buf, uint32_t size) {
    if (g_enabled && g_st.ready && buf && size >= 4) {
        int pend = __atomic_exchange_n(&g_pending, 0, __ATOMIC_ACQ_REL);
        if (pend & (1 << 20)) xm_set_params(&g_st, pend & 15, (pend >> 4) & 15, (pend >> 8) & 15, (pend >> 12) & 15, (pend >> 16) & 1);
        int16_t *p = (int16_t *) buf;
        uint32_t n = size / 4, i;
        for (i = 0; i < n; i++) {
            float l = (float) p[2 * i] * (1.0f / 32768.0f);
            float r = (float) p[2 * i + 1] * (1.0f / 32768.0f);
            xm_frame(&g_st, &l, &r);
            l *= 32767.0f; r *= 32767.0f;
            p[2 * i] = (int16_t) (l >= 0 ? l + 0.5f : l - 0.5f);
            p[2 * i + 1] = (int16_t) (r >= 0 ? r + 0.5f : r - 0.5f);
        }
    }
    return g_orig ? g_orig(self, buf, size) : 0;
}

/* Sustituye Enqueue en la tabla de funciones de `itf` (puntero a puntero a tabla). Devuelve 1 si queda instalado. */
int xm_patch_itf(void *itf, float fs) {
    void **vt;
    uintptr_t slot, page;
    if (!itf) return 0;
    vt = *(void ***) itf;
    if (!vt) return 0;
    if (vt[0] == (void *) xm_enqueue_hook) return 1;   /* ya instalado */
    if (!g_st.ready) xm_init(&g_st, fs);
    g_orig = (xm_enqueue_fn) vt[0];
    slot = (uintptr_t) &vt[0];
    page = slot & ~(uintptr_t) 4095;
    /* una sola pagina (la entrada de 8 bytes nunca cruza paginas); se deja escribible para no romper otras variables de esa pagina */
    if (mprotect((void *) page, 4096, 3 /* READ|WRITE */) != 0) return 0;
    __atomic_store_n(&vt[0], (void *) xm_enqueue_hook, __ATOMIC_SEQ_CST);
    return 1;
}

#if defined(__aarch64__)
static int xm_install(void) {
    void *h = dlopen("libxsynth.so", 2 | 4 /* RTLD_NOW | RTLD_NOLOAD */);
    uintptr_t base;
    void *a, *b, *c;
    if (!h) return 0;
    a = dlsym(h, "Java_net_duceng_xsynth_XSynth_createEngine");
    b = dlsym(h, "Java_net_duceng_xsynth_XSynth_createMidiPlayer");
    c = dlsym(h, "saAdapt");
    if (!a || !b || !c) return 0;
    base = (uintptr_t) a - XS_OFF_CREATE_ENGINE;
    if ((uintptr_t) b - base != XS_OFF_CREATE_PLAYER || (uintptr_t) c - base != XS_OFF_ADAPT) return 0; /* otra version del motor */
    return xm_patch_itf(*(void **) (base + XS_OFF_BQ_ITF), 44100.0f);
}
#else
static int xm_install(void) { return 0; }
#endif

/* JNI: net.duceng.xsynth.XMaster */
unsigned char Java_net_duceng_xsynth_XMaster_installHook(void *env, void *cls) { (void) env; (void) cls; return (unsigned char) xm_install(); }
void Java_net_duceng_xsynth_XMaster_setEnabled(void *env, void *cls, unsigned char on) { (void) env; (void) cls; g_enabled = on ? 1 : 0; }
void Java_net_duceng_xsynth_XMaster_setParams(void *env, void *cls, int eq, int width, int comp, int rev, int classic) {
    (void) env; (void) cls;
    __atomic_store_n(&g_pending, (eq & 15) | ((width & 15) << 4) | ((comp & 15) << 8) | ((rev & 15) << 12) | ((classic ? 1 : 0) << 16) | (1 << 20), __ATOMIC_RELEASE);
}
