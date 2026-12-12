/*
 * xmaster: cadena de masterizacion del StyleGrooveMidi's (estilo "teclado arreglista Yamaha").
 *   HPF 28 Hz -> EQ de 8 bandas (curva medida contra un PSR-SX600) -> EQ maestro seleccionable (tipos al estilo Yamaha:
 *   Flat / Pop / Powerful / Mellow / Bright / With Subwoofer / Loudness) -> imagen estereo (graves mono, ancho ajustable)
 *   -> compresor "glue" estereo (Natural / Rich / Light) -> limitador con anticipacion.
 * Con xm_set_params(s, 0, 1, 0, 1, 1) (modo clasico) el resultado es identico a la version anterior.
 * C99 sin dependencias de la libc salvo sinf/cosf/powf/log10f (libm). Se usa tanto dentro de la libreria
 * (libfluidsynth.so intermedia) como en el banco de pruebas de escritorio.
 */
#ifndef XMASTER_H
#define XMASTER_H

float sinf(float);
float cosf(float);
float powf(float, float);
float log10f(float);

#define XM_NBQ 10
#define XM_DRIVE 1.3f
#define XM_LA_MAX 256

typedef struct { float b0, b1, b2, a1, a2; float z1[2], z2[2]; } xm_bq;


/* ---- Reverb de placa de Dattorro (J. Dattorro, "Effect Design Part 1", 1997) ---- */
#define XM_RB 8192
#define XM_RMASK (XM_RB - 1)
typedef struct {
    float b[XM_RB];
    int w;
} xm_dl;
typedef struct {
    xm_dl pre, ia1, ia2, ia3, ia4, la1, ld1, la2, ld2, ra1, rd1, ra2, rd2;
    float bw_z, dampL, dampR, hp_z, tankL, tankR, lfo;
    int n_pre, n_ia1, n_ia2, n_ia3, n_ia4, n_la1, n_ld1, n_la2, n_ld2, n_ra1, n_rd1, n_ra2, n_rd2;
    int t[14];
    float decay, damp, bw, wet;
} xm_rev;

typedef struct {
    float fs;
    int ready;
    xm_rev rv;
    xm_bq bq[XM_NBQ];
    xm_bq lpb, lpb2, side1, side2, side3;
    /* EQ maestro seleccionable (tipos de EQ al estilo Yamaha) */
    xm_bq ueq[4];
    int ueq_n;
    float ueq_trim;              /* compensacion de nivel (lineal) para que cambiar de tipo no sea "mas volumen" */
    float width;                 /* multiplicador del canal lateral (1.0 = normal) */
    int side3_on;                /* 0 = imagen estereo de la version anterior (modo clasico) */
    /* compresor */
    float thr_db, ratio, knee_db, makeup_db, att, rel, gr_s;
    /* limitador */
    int la;                      /* muestras de anticipacion */
    float ceil_lin, lim_att, lim_rel, lim_g;
    float dl[2][XM_LA_MAX];
    float gt[XM_LA_MAX];
    int pos;
    float dn;
} xm_state;

static float xm_clampf(float v, float a, float b) { return v < a ? a : (v > b ? b : v); }
/* saturacion suave (tanh racional) que redondea los picos antes del limitador */
static float xm_soft(float x) {
    float y = x * XM_DRIVE;
    if (y > 3.0f) y = 3.0f; else if (y < -3.0f) y = -3.0f;
    y = y * (27.0f + y * y) / (27.0f + 9.0f * y * y);
    return y / (XM_DRIVE * (27.0f + XM_DRIVE * XM_DRIVE) / (27.0f + 9.0f * XM_DRIVE * XM_DRIVE));
}
static float xm_expo(float t_sec, float fs) { return 1.0f - powf(2.718281828f, -1.0f / (t_sec * fs)); }

/* RBJ biquad. type: 0 peaking, 1 low shelf, 2 high shelf, 3 high-pass */
static void xm_bq_set(xm_bq *q, int type, float fs, float f0, float gdb, float Q) {
    float A = powf(10.0f, gdb / 40.0f);
    float w = 6.283185307f * f0 / fs;
    float cw = cosf(w), sw = sinf(w);
    float al = sw / (2.0f * Q);
    float b0, b1, b2, a0, a1, a2;
    if (type == 0) {
        b0 = 1 + al * A; b1 = -2 * cw; b2 = 1 - al * A;
        a0 = 1 + al / A; a1 = -2 * cw; a2 = 1 - al / A;
    } else if (type == 1) {
        float sq = 2.0f * __builtin_sqrtf(A) * al;
        b0 = A * ((A + 1) - (A - 1) * cw + sq);
        b1 = 2 * A * ((A - 1) - (A + 1) * cw);
        b2 = A * ((A + 1) - (A - 1) * cw - sq);
        a0 = (A + 1) + (A - 1) * cw + sq;
        a1 = -2 * ((A - 1) + (A + 1) * cw);
        a2 = (A + 1) + (A - 1) * cw - sq;
    } else if (type == 2) {
        float sq = 2.0f * __builtin_sqrtf(A) * al;
        b0 = A * ((A + 1) + (A - 1) * cw + sq);
        b1 = -2 * A * ((A - 1) + (A + 1) * cw);
        b2 = A * ((A + 1) + (A - 1) * cw - sq);
        a0 = (A + 1) - (A - 1) * cw + sq;
        a1 = 2 * ((A - 1) - (A + 1) * cw);
        a2 = (A + 1) - (A - 1) * cw - sq;
    } else if (type == 4) {
        b0 = (1 - cw) / 2; b1 = 1 - cw; b2 = (1 - cw) / 2;
        a0 = 1 + al; a1 = -2 * cw; a2 = 1 - al;
    } else {
        b0 = (1 + cw) / 2; b1 = -(1 + cw); b2 = (1 + cw) / 2;
        a0 = 1 + al; a1 = -2 * cw; a2 = 1 - al;
    }
    q->b0 = b0 / a0; q->b1 = b1 / a0; q->b2 = b2 / a0; q->a1 = a1 / a0; q->a2 = a2 / a0;
    q->z1[0] = q->z1[1] = q->z2[0] = q->z2[1] = 0;
}


static void xm_dl_put(xm_dl *d, float v) { d->w = (d->w + 1) & XM_RMASK; d->b[d->w] = v; }
static float xm_dl_get(const xm_dl *d, int n) { return d->b[(d->w - n) & XM_RMASK]; }
static float xm_dl_getf(const xm_dl *d, float n) {
    int i = (int) n; float f = n - (float) i;
    return d->b[(d->w - i) & XM_RMASK] * (1.0f - f) + d->b[(d->w - i - 1) & XM_RMASK] * f;
}
/* pasa-todo: w = x - g*z ; y = z + g*w */
static float xm_ap(xm_dl *d, int n, float g, float x) {
    float z = xm_dl_get(d, n), w = x - g * z;
    xm_dl_put(d, w);
    return z + g * w;
}
static float xm_apm(xm_dl *d, int n, float mod, float g, float x) {
    float z = xm_dl_getf(d, (float) n + mod), w = x - g * z;
    xm_dl_put(d, w);
    return z + g * w;
}

static void xm_rev_init(xm_rev *r, float fs) {
    float k = fs / 29761.0f;
    static const int tp[14] = {266, 2974, 1913, 1996, 1990, 187, 1066, 353, 3627, 1228, 2673, 2111, 335, 121};
    int i;
    r->n_pre = (int) (0.010f * fs);
    r->n_ia1 = (int) (142 * k); r->n_ia2 = (int) (107 * k); r->n_ia3 = (int) (379 * k); r->n_ia4 = (int) (277 * k);
    r->n_la1 = (int) (672 * k); r->n_ld1 = (int) (4453 * k); r->n_la2 = (int) (1800 * k); r->n_ld2 = (int) (3720 * k);
    r->n_ra1 = (int) (908 * k); r->n_rd1 = (int) (4217 * k); r->n_ra2 = (int) (2656 * k); r->n_rd2 = (int) (3163 * k);
    for (i = 0; i < 14; i++) r->t[i] = (int) (tp[i] * k);
    r->decay = 0.46f; r->damp = 0.55f; r->bw = 0.85f; r->wet = 0.13f;
}

/* entrada mono; devuelve L/R humedos */
static void xm_rev_run(xm_rev *r, float in, float *oL, float *oR) {
    float x, lm, rm, a, yl, yr;
    r->lfo += 0.9f * 6.2831853f / 44100.0f; if (r->lfo > 6.2831853f) r->lfo -= 6.2831853f;
    lm = 6.0f * sinf(r->lfo); rm = 6.0f * cosf(r->lfo);
    /* quita graves de la entrada (la reverb no debe embarrar el bajo) */
    r->hp_z += 0.03f * (in - r->hp_z);
    x = in - r->hp_z;
    xm_dl_put(&r->pre, x);
    x = xm_dl_get(&r->pre, r->n_pre);
    r->bw_z += r->bw * (x - r->bw_z); x = r->bw_z;
    x = xm_ap(&r->ia1, r->n_ia1, 0.75f, x);
    x = xm_ap(&r->ia2, r->n_ia2, 0.75f, x);
    x = xm_ap(&r->ia3, r->n_ia3, 0.625f, x);
    x = xm_ap(&r->ia4, r->n_ia4, 0.625f, x);
    /* tanque izquierdo */
    a = xm_apm(&r->la1, r->n_la1, lm, -0.7f, x + r->decay * r->tankR);
    xm_dl_put(&r->ld1, a); a = xm_dl_get(&r->ld1, r->n_ld1);
    r->dampL += (1.0f - r->damp) * (a - r->dampL);
    a = xm_ap(&r->la2, r->n_la2, 0.5f, r->dampL * r->decay);
    xm_dl_put(&r->ld2, a);
    r->tankL = xm_dl_get(&r->ld2, r->n_ld2);
    /* tanque derecho */
    a = xm_apm(&r->ra1, r->n_ra1, rm, -0.7f, x + r->decay * r->tankL);
    xm_dl_put(&r->rd1, a); a = xm_dl_get(&r->rd1, r->n_rd1);
    r->dampR += (1.0f - r->damp) * (a - r->dampR);
    a = xm_ap(&r->ra2, r->n_ra2, 0.5f, r->dampR * r->decay);
    xm_dl_put(&r->rd2, a);
    r->tankR = xm_dl_get(&r->rd2, r->n_rd2);
    yl = xm_dl_get(&r->rd1, r->t[0]) + xm_dl_get(&r->rd1, r->t[1]) - xm_dl_get(&r->ra2, r->t[2]) + xm_dl_get(&r->rd2, r->t[3])
       - xm_dl_get(&r->ld1, r->t[4]) - xm_dl_get(&r->la2, r->t[5]) - xm_dl_get(&r->ld2, r->t[6]);
    yr = xm_dl_get(&r->ld1, r->t[7]) + xm_dl_get(&r->ld1, r->t[8]) - xm_dl_get(&r->la2, r->t[9]) + xm_dl_get(&r->ld2, r->t[10])
       - xm_dl_get(&r->rd1, r->t[11]) - xm_dl_get(&r->ra2, r->t[12]) - xm_dl_get(&r->rd2, r->t[13]);
    *oL = yl * 0.6f; *oR = yr * 0.6f;
}

/* ---- Tipos de EQ maestro. Las descripciones siguen los manuales de Yamaha (PSR-SX600/SX700/SX900, PSR-S670):
 *   Flat = sin cambios; Powerful = realza todo el espectro; Mellow = baja un poco los agudos; Bright = sube los agudos;
 *   With Subwoofer = baja los graves; Loudness = graves y agudos arriba, medios abajo. Pop es el tipo propio de la app.
 * Los numeros (frecuencia, ganancia, Q) son de la app: Yamaha no publica los de sus tipos. ---- */
typedef struct { int type; float f, g, q; } xm_band;
#define XM_NEQ 7
static const xm_band XM_EQ[XM_NEQ][4] = {
    /* 0 Flat      */ {{0, 1000, 0, 1}, {0, 1000, 0, 1}, {0, 1000, 0, 1}, {0, 1000, 0, 1}},
    /* 1 Pop       */ {{1,  110,  2.2f, 0.7f}, {0, 1600, -1.8f, 0.5f}, {2,  9500,  1.0f, 0.7f}, {0, 1000, 0, 1}},
    /* 2 Powerful  */ {{1,  100,  2.5f, 0.7f}, {0,  900,  1.0f, 0.7f}, {0, 3500,  2.0f, 0.8f}, {2,  9000,  2.5f, 0.7f}},
    /* 3 Mellow    */ {{1,  150,  0.8f, 0.7f}, {0, 2800, -1.0f, 0.8f}, {2, 5000, -2.5f, 0.7f}, {0, 1000, 0, 1}},
    /* 4 Bright    */ {{0,  300, -0.8f, 0.8f}, {2, 4000,  3.0f, 0.7f}, {0, 10000, 1.5f, 0.8f}, {0, 1000, 0, 1}},
    /* 5 Subwoofer */ {{1,  120, -4.0f, 0.7f}, {1,   50, -2.0f, 0.9f}, {0, 1000, 0, 1}, {0, 1000, 0, 1}},
    /* 6 Loudness  */ {{1,   90,  4.0f, 0.7f}, {0, 1500, -1.0f, 0.7f}, {2, 8000,  3.0f, 0.7f}, {0, 1000, 0, 1}}};
static const int XM_EQ_N[XM_NEQ] = {0, 3, 4, 3, 3, 2, 3};
static const float XM_EQ_TRIM_DB[XM_NEQ] = {0.0f, -0.6f, -1.5f, 0.2f, -1.2f, 0.6f, -1.5f};  /* medidos: cambiar de tipo no debe ser solo "mas volumen" */
static const float XM_WIDTH[3] = {0.75f, 1.0f, 1.3f};
static const float XM_REV_WET[3] = {0.07f, 0.13f, 0.19f};

#ifndef XM_RICH_THR
#define XM_RICH_THR -24.0f
#endif
#ifndef XM_RICH_RATIO
#define XM_RICH_RATIO 2.0f
#endif
#ifndef XM_RICH_MAKEUP
#define XM_RICH_MAKEUP 6.5f
#endif
/* eq: 0..6, width: 0..2, comp: 0..2, rev: 0..2, classic: 1 = cadena identica a la version anterior (ignora los otros cuatro).
 * Se puede llamar en cualquier momento (hilo de audio o antes de empezar). */
static void xm_set_params(xm_state *s, int eq, int width, int comp, int rev, int classic) {
    int i;
    if (classic) { eq = 0; width = 1; comp = 0; rev = 1; }
    s->side3_on = classic ? 0 : 1;
    if (eq < 0 || eq >= XM_NEQ) eq = 0;
    if (width < 0 || width > 2) width = 1;
    if (comp < 0 || comp > 2) comp = 0;
    if (rev < 0 || rev > 2) rev = 1;
    s->ueq_n = XM_EQ_N[eq];
    for (i = 0; i < s->ueq_n; i++) {
        const xm_band *b = &XM_EQ[eq][i];
        float z1a = s->ueq[i].z1[0], z1b = s->ueq[i].z1[1], z2a = s->ueq[i].z2[0], z2b = s->ueq[i].z2[1];
        xm_bq_set(&s->ueq[i], b->type, s->fs, b->f, b->g, b->q);
        s->ueq[i].z1[0] = z1a; s->ueq[i].z1[1] = z1b; s->ueq[i].z2[0] = z2a; s->ueq[i].z2[1] = z2b;  /* sin clics al cambiar */
    }
    s->ueq_trim = powf(10.0f, XM_EQ_TRIM_DB[eq] / 20.0f);
    s->width = XM_WIDTH[width];
    s->rv.wet = XM_REV_WET[rev];
    if (comp == 0) {          /* Natural (la de siempre) */
        s->thr_db = -22.0f; s->ratio = 1.6f; s->knee_db = 10.0f; s->makeup_db = 3.2f;
        s->att = xm_expo(0.012f, s->fs); s->rel = xm_expo(0.18f, s->fs);
    } else if (comp == 1) {   /* Rich: mas cuerpo y densidad (mas volumen aparente, como un teclado Yamaha) */
        s->thr_db = XM_RICH_THR; s->ratio = XM_RICH_RATIO; s->knee_db = 10.0f; s->makeup_db = XM_RICH_MAKEUP;
        s->att = xm_expo(0.010f, s->fs); s->rel = xm_expo(0.15f, s->fs);
    } else {                  /* Light: casi transparente, mas dinamica */
        s->thr_db = -20.0f; s->ratio = 1.25f; s->knee_db = 12.0f; s->makeup_db = 2.2f;
        s->att = xm_expo(0.015f, s->fs); s->rel = xm_expo(0.22f, s->fs);
    }
}

static void xm_init(xm_state *s, float fs) {
    int i;
    char *p = (char *) s;
    for (i = 0; i < (int) sizeof(*s); i++) p[i] = 0;
    s->fs = fs;
    xm_bq_set(&s->bq[0], 3, fs, 22.0f, 0, 0.707f);
    /* curva de correccion (comparada con un PSR-SX600 reproduciendo el mismo estilo) */
    xm_bq_set(&s->bq[1], 1, fs, 70.0f, 2.0f, 0.8f);      /* cuerpo/bombo */
    xm_bq_set(&s->bq[2], 0, fs, 125.0f, 1.8f, 0.9f);     /* pegada del bajo */
    xm_bq_set(&s->bq[3], 0, fs, 330.0f, -0.5f, 0.8f);    /* cuerpo de medios graves (la app quedaba 4 dB corta) */
    xm_bq_set(&s->bq[4], 0, fs, 800.0f, -1.5f, 0.7f);    /* medios */
    xm_bq_set(&s->bq[5], 0, fs, 1700.0f, -0.5f, 0.8f);
    xm_bq_set(&s->bq[6], 0, fs, 6200.0f, 0.0f, 0.8f);    /* presencia/brillo (medido: 4-5 dB cortos en 2-8 kHz) */
    xm_bq_set(&s->bq[7], 2, fs, 11000.0f, 1.0f, 0.7f);   /* aire */
    xm_bq_set(&s->bq[9], 0, fs, 3200.0f, 3.5f, 0.7f);    /* ataque de caja, cuerdas, guitarras */
    xm_bq_set(&s->bq[8], 0, fs, 38.0f, 2.5f, 0.9f);     /* subgrave del bombo/bajo */
    s->thr_db = -22.0f; s->ratio = 1.6f; s->knee_db = 10.0f; s->makeup_db = 3.2f;
    s->att = xm_expo(0.012f, fs); s->rel = xm_expo(0.18f, fs); s->gr_s = 0;
    s->la = (int) (0.002f * fs); if (s->la < 8) s->la = 8; if (s->la > XM_LA_MAX - 1) s->la = XM_LA_MAX - 1;
    s->ceil_lin = 0.96f; s->lim_att = xm_expo(0.0004f, fs); s->lim_rel = xm_expo(0.09f, fs); s->lim_g = 1.0f;
    s->pos = 0;
    s->dn = 1e-18f;
    for (i = 0; i < XM_LA_MAX; i++) s->gt[i] = 1.0f;
    xm_bq_set(&s->lpb, 3, fs, 90.0f, 0, 0.707f);          /* bajo mono: se filtra el canal "lateral" (4o orden, 200 Hz) */
    xm_bq_set(&s->lpb2, 3, fs, 90.0f, 0, 0.707f);
    xm_bq_set(&s->side1, 0, fs, 1100.0f, 3.0f, 0.6f);      /* mas abierto en medios: instrumentos separados */
    xm_bq_set(&s->side2, 0, fs, 4500.0f, 1.5f, 0.7f);
    xm_bq_set(&s->side3, 0, fs, 400.0f, -6.0f, 2.0f);      /* pico lateral estrecho en 400 Hz: lo que se abre ahi suena hueco; el SX600 lo lleva mucho mas centrado (medido) */
    xm_rev_init(&s->rv, fs);
    s->ueq_n = 0; s->ueq_trim = 1.0f; s->width = 1.0f;
    s->ready = 1;
}

static float xm_bq_run(xm_bq *q, int c, float x) {
    float y = q->b0 * x + q->z1[c];
    q->z1[c] = q->b1 * x - q->a1 * y + q->z2[c];
    q->z2[c] = q->b2 * x - q->a2 * y;
    return y;
}

/* un par de muestras (L,R) en +-1.0 */
static void xm_frame(xm_state *s, float *l, float *r) {
    int i, n;
    float a, b;
    s->dn = -s->dn;           /* evita numeros denormales (picos de CPU) en silencio */
    a = *l + s->dn; b = *r + s->dn;
    {
        float rl, rr;
        xm_rev_run(&s->rv, (a + b) * 0.5f, &rl, &rr);
        a += s->rv.wet * rl; b += s->rv.wet * rr;
    }
    float lvl, db, over, gr, gm, pk, g;
    for (i = 0; i < XM_NBQ; i++) { a = xm_bq_run(&s->bq[i], 0, a); b = xm_bq_run(&s->bq[i], 1, b); }
    for (i = 0; i < s->ueq_n; i++) { a = xm_bq_run(&s->ueq[i], 0, a); b = xm_bq_run(&s->ueq[i], 1, b); }
    if (s->ueq_n) { a *= s->ueq_trim; b *= s->ueq_trim; }
    /* imagen estereo: graves en mono (centrados y firmes) y medios mas abiertos (mas separacion entre instrumentos) */
    {
        float m, sd;
        m = (a + b) * 0.5f; sd = (a - b) * 0.5f;
        sd = xm_bq_run(&s->lpb2, 0, xm_bq_run(&s->lpb, 0, sd));
        sd = xm_bq_run(&s->side1, 0, sd);
        sd = xm_bq_run(&s->side2, 0, sd);
        if (s->side3_on) sd = xm_bq_run(&s->side3, 0, sd);
        if (s->width != 1.0f) sd *= s->width;
        a = m + sd; b = m - sd;
    }
    /* compresor */
    lvl = (a < 0 ? -a : a); pk = (b < 0 ? -b : b); if (pk > lvl) lvl = pk;
    db = 20.0f * log10f(lvl + 1e-7f);
    over = db - s->thr_db;
    if (2.0f * over < -s->knee_db) gr = 0;
    else if (2.0f * (over < 0 ? -over : over) <= s->knee_db) {
        float t = over + s->knee_db * 0.5f;
        gr = (1.0f / s->ratio - 1.0f) * t * t / (2.0f * s->knee_db);
    } else gr = (1.0f / s->ratio - 1.0f) * over;
    if (gr < s->gr_s) s->gr_s += (gr - s->gr_s) * s->att; else s->gr_s += (gr - s->gr_s) * s->rel;
    g = powf(10.0f, (s->gr_s + s->makeup_db) / 20.0f);
    a *= g; b *= g;
    a = xm_soft(a); b = xm_soft(b);
    /* limitador con anticipacion */
    n = s->la;
    s->dl[0][s->pos] = a; s->dl[1][s->pos] = b;
    pk = (a < 0 ? -a : a); lvl = (b < 0 ? -b : b); if (lvl > pk) pk = lvl;
    s->gt[s->pos] = (pk > s->ceil_lin) ? s->ceil_lin / pk : 1.0f;
    gm = 1.0f;
    for (i = 0; i <= n; i++) { float v = s->gt[(s->pos - i + XM_LA_MAX) % XM_LA_MAX]; if (v < gm) gm = v; }
    if (gm < s->lim_g) s->lim_g += (gm - s->lim_g) * s->lim_att; else s->lim_g += (gm - s->lim_g) * s->lim_rel;
    {
        int dpos = (s->pos - n + XM_LA_MAX) % XM_LA_MAX;
        float oa = s->dl[0][dpos] * s->lim_g, ob = s->dl[1][dpos] * s->lim_g;
        *l = xm_clampf(oa, -1.0f, 1.0f); *r = xm_clampf(ob, -1.0f, 1.0f);
    }
    s->pos = (s->pos + 1) % XM_LA_MAX;
}

#endif
