package net.duceng.xmidi.ui;

import android.R;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes5.dex */
public final class Fx {
    public static final int BG_BOT = -16250612;
    public static final int BG_TOP = -14933976;
    public static final int CARD_BOT = -15263199;
    public static final int CARD_TOP = -14012614;
    public static final int GOLD = -3562148;
    public static final int GOLD_LIGHT = -7526;
    public static final int MINT = -10556716;
    public static final int SERIES_E = 1;
    public static final int SERIES_GENERIC = 0;
    public static final int SERIES_SX = 2;
    public static final String[] FAMILY_NAME = {"Piano", "Percusión cromática", "Órgano", "Guitarra", "Bajo", "Cuerdas", "Ensamble", "Metales", "Maderas", "Flautas", "Lead", "Pad", "Efectos synth", "Étnicos", "Percusivos", "Sonidos FX"};
    public static final String DRUM_EMOJI = "🥁";
    private static final String[] FAMILY_EMOJI = {"🎹", "🔔", "⛪", "🎸", "🎸", "🎻", "🎼", "🎺", "🎷", "🎶", "⚡", "☁️", "✨", "🌍", DRUM_EMOJI, "🌊"};
    private static final int[][] FAMILY_COL = {new int[]{-9786881, -14593864}, new int[]{-11699, -3899648}, new int[]{-4616961, -10866768}, new int[]{-30117, -4706289}, new int[]{-38005, -6548936}, new int[]{-1924005, -7714284}, new int[]{-10559296, -15695766}, new int[]{-15801, -2530806}, new int[]{-7347350, -13661668}, new int[]{-8396545, -15041880}, new int[]{-41006, -7726472}, new int[]{-6641665, -12959824}, new int[]{-4132609, -12944742}, new int[]{-1526934, -7710182}, new int[]{-34182, -6285288}, new int[]{-8728376, -14718352}};
    private static final Pattern SX = Pattern.compile("psr[-_ ]?sx|sx[-_ ]?\\d{3}|(^|[^a-z0-9])sx([^a-z0-9]|$)|genos|tyros|psr[-_ ]?s\\d{3}|\\bsx\\b");
    private static final Pattern E = Pattern.compile("psr[-_ ]?e|(^|[^a-z0-9])e[-_ ]?[3-4]\\d\\d([^0-9]|$)");
    private static final HashMap<String, Integer> SERIES_CACHE = new HashMap<>();

    private Fx() {
    }

    public static int dp(Context c, float v) {
        return (int) ((c.getResources().getDisplayMetrics().density * v) + 0.5f);
    }

    public static GradientDrawable grad(int top, int bottom, float radiusDp, int stroke, float strokeDp, Context c) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{top, bottom});
        g.setCornerRadius(dp(c, radiusDp));
        if (strokeDp > 0.0f) {
            g.setStroke(dp(c, strokeDp), stroke);
        }
        return g;
    }

    public static Drawable cardBg(Context c, boolean selected) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{R.attr.state_pressed}, grad(-9741777, -13752556, 14.0f, GOLD_LIGHT, 1.5f, c));
        if (selected) {
            s.addState(new int[0], grad(-11911908, -14542582, 14.0f, GOLD_LIGHT, 2.0f, c));
        } else {
            s.addState(new int[0], grad(CARD_TOP, CARD_BOT, 14.0f, -12959924, 1.0f, c));
        }
        return s;
    }

    public static TextView badge(Context c, String text, int top, int bottom, int sizeDp, float textSp) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setGravity(17);
        t.setTextSize(textSp);
        t.setTextColor(-1);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setShadowLayer(4.0f, 0.0f, 2.0f, -1728053248);
        t.setIncludeFontPadding(false);
        setBadgeColors(c, t, top, bottom);
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return t;
    }

    public static void setBadgeColors(Context c, TextView t, int top, int bottom) {
        GradientDrawable base = grad(top, bottom, 14.0f, 1728053247, 1.0f, c);
        GradientDrawable gloss = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{1728053247, 16777215});
        gloss.setCornerRadius(dp(c, 12.0f));
        LayerDrawable ld = new LayerDrawable(new Drawable[]{base, gloss});
        ld.setLayerInset(1, dp(c, 3.0f), dp(c, 3.0f), dp(c, 3.0f), dp(c, 22.0f));
        t.setBackground(ld);
    }

    public static void pressFx(View v) {
        v.setOnTouchListener(new View.OnTouchListener() { // from class: net.duceng.xmidi.ui.Fx.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == 0) {
                    view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(70L).start();
                    return false;
                }
                if (a == 1 || a == 3) {
                    view.animate().scaleX(1.0f).scaleY(1.0f).setDuration(180L).setInterpolator(new OvershootInterpolator(2.2f)).start();
                    return false;
                }
                return false;
            }
        });
    }

    public static void popIn(View v, int index) {
        v.animate().cancel();
        v.setAlpha(0.0f);
        v.setTranslationY(28.0f);
        v.animate().alpha(1.0f).translationY(0.0f).setStartDelay(((long) Math.min(index, 14)) * 22).setDuration(260L).start();
    }

    public static String voiceEmoji(int program) {
        if (program >= 128) {
            return FAMILY_EMOJI[3];
        }
        int f = Math.max(0, Math.min(127, program)) / 8;
        if (program >= 16 && program <= 20) {
            return "🎹";
        }
        return FAMILY_EMOJI[f];
    }

    public static int[] voiceColors(int program) {
        return program >= 128 ? FAMILY_COL[3] : FAMILY_COL[Math.max(0, Math.min(127, program)) / 8];
    }

    public static int familyOf(int program) {
        if (program >= 128) {
            return 3;
        }
        return Math.max(0, Math.min(127, program)) / 8;
    }

    public static String familyEmoji(int family) {
        return FAMILY_EMOJI[family];
    }

    public static int[] familyColors(int family) {
        return FAMILY_COL[family];
    }

    public static synchronized int seriesOf(File f) {
        String key = f.getAbsolutePath() + "|" + f.lastModified();
        Integer cached = SERIES_CACHE.get(key);
        if (cached != null) {
            return cached.intValue();
        }
        int res = 0;
        String n = f.getName().toLowerCase(Locale.ROOT);
        if (SX.matcher(n).find()) {
            res = 2;
        } else if (E.matcher(n).find()) {
            res = 1;
        } else {
            try {
                FileInputStream in = new FileInputStream(f);
                byte[] b = new byte[2048];
                int len = in.read(b);
                in.close();
                String head = new String(b, 0, Math.max(0, len), "ISO-8859-1");
                if (head.contains("SFF2")) {
                    res = 2;
                } else if (head.contains("SFF1")) {
                    res = 1;
                }
            } catch (Throwable th) {
            }
        }
        SERIES_CACHE.put(key, Integer.valueOf(res));
        return res;
    }

    public static int seriesRes(int s) {
        if (s == 2) {
            return net.duceng.xsynth.R.drawable.badge_sx;
        }
        return s == 1 ? net.duceng.xsynth.R.drawable.badge_e : net.duceng.xsynth.R.drawable.badge_note;
    }

    public static ImageView imageBadge(Context c, int resId, int sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(resId);
        v.setScaleType(ImageView.ScaleType.FIT_CENTER);
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return v;
    }

    public static String seriesLabel(int s) {
        if (s == 2) {
            return "PSR-SX";
        }
        return s == 1 ? "PSR-E" : "ESTILO";
    }

    public static String seriesBadgeText(int s) {
        if (s == 2) {
            return "SX";
        }
        return s == 1 ? "E" : "♫";
    }

    public static int[] seriesColors(int s) {
        if (s == 2) {
            return new int[]{-11746305, -14986538};
        }
        int[] iArr = new int[2];
        if (s == 1) {
            iArr[0] = -11803750;
            iArr[1] = -15762856;
            return iArr;
        }
        iArr[0] = -5206785;
        iArr[1] = -10865464;
        return iArr;
    }
}
