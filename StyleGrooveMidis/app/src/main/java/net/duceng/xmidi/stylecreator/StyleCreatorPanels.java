package net.duceng.xmidi.stylecreator;

import android.view.View;
import java.util.ArrayList;
import java.util.List;

/**
 * Sitio donde los demas turnos enchufan sus paneles. Cada panel se registra con register(...) en el bloque
 * static de StyleCreatorActivity.registerPanels() y aparece en su pestana (Pistas, Editar o Ajustes).
 * Lo que aun no esta hecho se registra con comingSoon(...) y muestra "Proximamente".
 */
public final class StyleCreatorPanels {
    public static final int TAB_TRACKS = 0, TAB_EDIT = 1, TAB_SETTINGS = 2;

    /** Lo que un panel puede pedirle a la pantalla. */
    public interface Ctx {
        StyleProject project();
        /** Seccion que se esta editando (por ejemplo "Main A"). */
        String section();
        /** Canal elegido (8..15). */
        int channel();
        /** El panel cambio el proyecto: guarda borrador, refresca y reinicia la vista previa. */
        void changed();
        void toast(String msg);
        android.content.Context context();
        net.duceng.xsynth.Synth synth();
        /** Para la vista previa (antes de abrir un editor propio). */
        void stopPlayback();
    }

    public interface Factory {
        View create(Ctx ctx);
    }

    public static final class Entry {
        public final int tab;
        public final String title;
        public final Factory factory; // null = Proximamente
        public final String owner;    // quien lo hace (por ejemplo "Turno 2")
        Entry(int tab, String title, Factory factory, String owner) {
            this.tab = tab; this.title = title; this.factory = factory; this.owner = owner;
        }
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();

    private StyleCreatorPanels() {}

    public static void register(int tab, String title, Factory factory) {
        ENTRIES.add(new Entry(tab, title, factory, null));
    }

    public static void comingSoon(int tab, String title, String owner) {
        ENTRIES.add(new Entry(tab, title, null, owner));
    }

    /** Quita las entradas "Proximamente" de ese titulo (cuando un turno registra el panel real). */
    public static void replaceComingSoon(int tab, String title, Factory factory) {
        for (int i = 0; i < ENTRIES.size(); i++) {
            Entry e = ENTRIES.get(i);
            if (e.tab == tab && e.title.equals(title) && e.factory == null) ENTRIES.remove(i--);
        }
        register(tab, title, factory);
    }

    public static List<Entry> entries(int tab) {
        List<Entry> out = new ArrayList<>();
        for (Entry e : ENTRIES) if (e.tab == tab) out.add(e);
        return out;
    }
}
