package net.duceng.xmidi.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.SparseArray;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import java.util.Locale;
import net.duceng.xsynth.R;

/**
 * Pantallita principal: voces (Left, Right 1-3), panel naranja del ritmo, panel gris de grabaciones y
 * las 6 partes del ritmo. Se dibuja entera sobre el molde del usuario (772 x 296 unidades, con las mismas
 * medidas del ejemplo) y se escala al espacio disponible, asi que las proporciones siempre son las del molde.
 */
public class MoldPanel extends View {
    public static final float MW = 772f;
    public static final float MH = 296f;

    public interface Listener {
        void onVoicePick(int cell);

        void onVoiceMixer(int cell);

        void onVoiceToggle(int cell);

        void onVoiceOptions(int cell);

        void onStyle();

        void onRec();

        void onPart(int part);
    }

    // regiones tocables
    private static final int R_NONE = -1;
    private static final int R_VOICE = 0;   // 0..3
    private static final int R_CHIP = 10;   // 10..13
    private static final int R_STYLE = 20;
    private static final int R_REC = 21;
    private static final int R_PART = 30;   // 30..35

    // geometria (unidades del molde)
    private static final float[] BAN_L = {13.5f, 201f, 388f, 575f};
    private static final float[] BAN_R = {196.5f, 383.5f, 570f, 758f};
    private static final float BAN_T = 45f;
    private static final float BAN_B = 121.5f;
    private static final float[] CELL_X0 = {0f, 198f, 385f, 572f};
    private static final float[] CELL_X1 = {198f, 385f, 572f, 772f};
    private static final float PART_Y0 = 257.5f;
    private static final float PART_Y1 = 292.5f;
    private static final float PART_W = 124.5f;
    private static final float PART_STEP = 128f;
    private static final float PART_X0 = 4f;

    private static final String[][] PART_TEXT = {{"standard", "kit 1"}, {"standard", "kit 2"}, {"BASS"}, {"CHORDS"}, {"PAD"}, {"FRASES"}};
    private static final int[] PART_ICON = {R.drawable.ic_part_drums, R.drawable.ic_part_drums, R.drawable.ic_part_bass,
            R.drawable.ic_part_chords, R.drawable.ic_part_pad, R.drawable.ic_part_phrase};

    private static final int BLUE_TOP = 0xff2a52c2;
    private static final int BLUE_BOT = 0xff1f409f;
    private static final int ORANGE_TOP = 0xffe86b0c;
    private static final int ORANGE_BOT = 0xffd95c02;
    private static final int GRAY_TOP = 0xff65777e;
    private static final int GRAY_BOT = 0xff566870;

    private Listener listener;

    // estado
    private final String[] vName = {"", "", "", ""};
    private final String[] vTag = {"", "", "", ""};
    private final String[] vLabel = {"Left", "Right1", "Right2", "Right3"};
    private final int[] vBanner = new int[4];
    private final boolean[] vOn = new boolean[4];
    private String styleName = "";
    private int badgeRes;
    private String meter = "4/4";
    private String bpm = "";
    private String section = "";
    private String recName;      // null = sin grabacion elegida
    private String recCount = "=0";
    private final boolean[] partOn = {true, true, true, true, true, true};
    private int nameColor = 0xffffffff;
    private float nameAlpha = 1f;
    private float badgeScaleX = 1f;
    private float badgeScale = 1f;

    // dibujo
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rf = new RectF();
    private final Rect src = new Rect();
    private final Rect dst = new Rect();
    private final SparseArray<Bitmap> bmpCache = new SparseArray<Bitmap>();
    private final SparseArray<Bitmap> trimCache = new SparseArray<Bitmap>();
    private final Typeface medium = Typeface.create("sans-serif-medium", Typeface.NORMAL);
    private final Typeface condensed = Typeface.create("sans-serif-condensed", Typeface.NORMAL);
    private Shader blueShader;
    private Shader orangeShader;
    private Shader grayShader;

    // toque
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int downRegion = R_NONE;
    private boolean longFired;
    private float downX;
    private float downY;
    private int pressed = R_NONE;
    private final Runnable longPress = new Runnable() {
        @Override
        public void run() {
            if (MoldPanel.this.downRegion == R_NONE || MoldPanel.this.listener == null) {
                return;
            }
            int r = MoldPanel.this.downRegion;
            if (r >= R_VOICE && r < R_VOICE + 4) {
                MoldPanel.this.longFired = true;
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                MoldPanel.this.listener.onVoiceMixer(r - R_VOICE);
            } else if (r >= R_CHIP && r < R_CHIP + 4) {
                MoldPanel.this.longFired = true;
                performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
                MoldPanel.this.listener.onVoiceOptions(r - R_CHIP);
            }
        }
    };

    public MoldPanel(Context context) {
        this(context, null);
    }

    public MoldPanel(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClickable(true);
        this.blueShader = new LinearGradient(0, 3.5f, 0, 157.5f, BLUE_TOP, BLUE_BOT, Shader.TileMode.CLAMP);
        this.orangeShader = new LinearGradient(0, 162.5f, 0, 254.5f, ORANGE_TOP, ORANGE_BOT, Shader.TileMode.CLAMP);
        this.grayShader = new LinearGradient(0, 162.5f, 0, 254.5f, GRAY_TOP, GRAY_BOT, Shader.TileMode.CLAMP);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    // ------------------------------------------------------------- datos
    public void setVoice(int cell, String tag, String name, int bannerRes, boolean on, String label) {
        boolean ch = false;
        if (!eq(this.vTag[cell], tag)) {
            this.vTag[cell] = tag;
            ch = true;
        }
        if (!eq(this.vName[cell], name)) {
            this.vName[cell] = name;
            ch = true;
        }
        if (this.vBanner[cell] != bannerRes) {
            this.vBanner[cell] = bannerRes;
            ch = true;
        }
        if (this.vOn[cell] != on) {
            this.vOn[cell] = on;
            ch = true;
        }
        if (!eq(this.vLabel[cell], label)) {
            this.vLabel[cell] = label;
            ch = true;
        }
        if (ch) {
            invalidate();
        }
    }

    public void setStyle(String name, int badge) {
        String n = name == null ? "" : name;
        boolean changed = !n.equals(this.styleName);
        this.styleName = n;
        this.badgeRes = badge;
        if (changed) {
            animateStyleChange();
        }
        invalidate();
    }

    public void setStyleInfo(String meter, String bpm, String section) {
        if (eq(this.meter, meter) && eq(this.bpm, bpm) && eq(this.section, section)) {
            return;
        }
        this.meter = meter;
        this.bpm = bpm;
        this.section = section;
        invalidate();
    }

    public void setRec(String name, int count) {
        String c = "=" + count;
        if (eq(this.recName, name) && c.equals(this.recCount)) {
            return;
        }
        this.recName = name;
        this.recCount = c;
        invalidate();
    }

    public void setPartOn(int part, boolean on) {
        if (this.partOn[part] != on) {
            this.partOn[part] = on;
            invalidate();
        }
    }

    /** Color del nombre del ritmo (late con el pulso). */
    public void setGlow(int color) {
        if (this.nameColor != color) {
            this.nameColor = color;
            invalidate();
        }
    }

    public void pulseBadge() {
        ValueAnimator a = ValueAnimator.ofFloat(1.12f, 1f);
        a.setDuration(240);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator va) {
                MoldPanel.this.badgeScale = (Float) va.getAnimatedValue();
                invalidate();
            }
        });
        a.start();
    }

    private void animateStyleChange() {
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(420);
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator va) {
                float f = (Float) va.getAnimatedValue();
                MoldPanel.this.nameAlpha = f;
                MoldPanel.this.badgeScaleX = f;
                invalidate();
            }
        });
        a.start();
    }

    private static boolean eq(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    // ------------------------------------------------------------ bitmaps
    private Bitmap bmp(int res) {
        if (res == 0) {
            return null;
        }
        Bitmap b = this.bmpCache.get(res);
        if (b == null) {
            try {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inScaled = false;
                b = BitmapFactory.decodeResource(getResources(), res, o);
            } catch (Throwable t) {
                b = null;
            }
            if (b != null) {
                this.bmpCache.put(res, b);
            }
        }
        return b;
    }

    /** Bitmap sin el margen transparente (los iconos de serie vienen con relleno). */
    private Bitmap trimmed(int res) {
        Bitmap b = this.trimCache.get(res);
        if (b != null) {
            return b;
        }
        Bitmap s = bmp(res);
        if (s == null) {
            return null;
        }
        int w = s.getWidth();
        int h = s.getHeight();
        int[] px = new int[w * h];
        s.getPixels(px, 0, w, 0, 0, w, h);
        int minX = w;
        int minY = h;
        int maxX = -1;
        int maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((px[y * w + x] >>> 24) > 24) {
                    if (x < minX) {
                        minX = x;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }
        if (maxX < minX || maxY < minY) {
            b = s;
        } else {
            b = Bitmap.createBitmap(s, minX, minY, maxX - minX + 1, maxY - minY + 1);
        }
        this.trimCache.put(res, b);
        return b;
    }

    // -------------------------------------------------------------- dibujo
    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w / MW, h / MH);
        float ox = (w - MW * s) / 2f;
        float oy = (h - MH * s) / 2f;
        c.save();
        c.translate(ox, oy);
        c.scale(s, s);
        drawFrame(c);
        drawVoices(c);
        drawStyle(c);
        drawRec(c);
        drawParts(c);
        drawPressed(c);
        c.restore();
    }

    private void fillRound(Canvas c, float l, float t, float r, float b, float rad, Shader sh, int color) {
        this.rf.set(l, t, r, b);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(sh);
        this.paint.setColor(color);
        c.drawRoundRect(this.rf, rad, rad, this.paint);
        this.paint.setShader(null);
    }

    private void drawFrame(Canvas c) {
        fillRound(c, 0, 0, MW, MH, 7, null, 0xff08090b);
        fillRound(c, 2f, 3.5f, 768f, 157.5f, 10, this.blueShader, 0xff2247b4);
        // division entre Left y Right
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(0xff08090b);
        c.drawRect(196.5f, 3.5f, 199f, 157.5f, this.paint);
    }

    private void drawVoices(Canvas c) {
        for (int i = 0; i < 4; i++) {
            float bl = BAN_L[i];
            float br = BAN_R[i];
            boolean on = this.vOn[i];
            // banner (recorte centrado)
            Bitmap b = bmp(this.vBanner[i]);
            if (b != null) {
                float tw = br - bl;
                float th = BAN_B - BAN_T;
                float bw = b.getWidth();
                float bh = b.getHeight();
                float k = Math.max(tw / bw, th / bh);
                int cw = Math.round(tw / k);
                int ch = Math.round(th / k);
                int sx = (b.getWidth() - cw) / 2;
                int sy = (b.getHeight() - ch) / 2;
                this.src.set(sx, sy, sx + cw, sy + ch);
                this.rf.set(bl, BAN_T, br, BAN_B);
                this.paint.setAlpha(on ? 255 : 105);
                c.drawBitmap(b, this.src, this.rf, this.paint);
                this.paint.setAlpha(255);
            } else {
                fillRound(c, bl, BAN_T, br, BAN_B, 0, null, 0xff10245e);
            }
            // categoria (arriba, pequeña) y nombre de la voz
            this.text.setStyle(Paint.Style.FILL);
            this.text.setTypeface(Typeface.DEFAULT);
            this.text.setLetterSpacing(0f);
            this.text.setTextAlign(Paint.Align.LEFT);
            this.text.setColor(on ? 0xdfffffff : 0x80ffffff);
            this.text.setTextSize(9f);
            String tag = this.vTag[i] == null ? "" : this.vTag[i];
            c.drawText(fit(tag, br - bl - 14f, 9f, 6.5f), bl + 8f, 21f, this.text);
            this.text.setTypeface(this.medium);
            this.text.setColor(on ? 0xffffffff : 0x99ffffff);
            String nm = this.vName[i] == null ? "" : this.vName[i];
            c.drawText(fit(nm, br - bl - 12f, 16.5f, 10.5f), bl + 8f, 39f, this.text);
            // etiqueta pequeña (Left / Right1 / Right2 / Right3): blanca = activa
            float cl = bl + 3f;
            this.rf.set(cl, 127f, cl + 60f, 151f);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(on ? 0xfff6f8ff : 0xff172a78);
            c.drawRoundRect(this.rf, 4f, 4f, this.paint);
            this.text.setTypeface(Typeface.DEFAULT_BOLD);
            this.text.setTextAlign(Paint.Align.CENTER);
            this.text.setColor(on ? 0xff0a1a60 : 0xff6f89e0);
            String lab = this.vLabel[i] == null ? "" : this.vLabel[i];
            this.text.setTextSize(11.5f);
            c.drawText(fit(lab, 56f, 11.5f, 8f), cl + 30f, 143.5f, this.text);
        }
    }

    private void drawStyle(Canvas c) {
        fillRound(c, 4f, 162.5f, 478f, 254.5f, 7, this.orangeShader, 0xffe06204);
        this.text.setTextAlign(Paint.Align.LEFT);
        this.text.setTypeface(Typeface.DEFAULT);
        this.text.setLetterSpacing(0.04f);
        this.text.setColor(0xffffffff);
        this.text.setTextSize(10.5f);
        c.drawText("Style", 12f, 178.5f, this.text);
        c.drawText(this.meter == null ? "" : this.meter, 271f, 178.5f, this.text);
        this.text.setTextAlign(Paint.Align.RIGHT);
        c.drawText(this.section == null ? "" : this.section, 466f, 178.5f, this.text);
        // ♪ = tempo
        this.text.setTextAlign(Paint.Align.LEFT);
        this.text.setLetterSpacing(0f);
        this.text.setTypeface(this.medium);
        this.text.setTextSize(21f);
        c.drawText("♪=" + (this.bpm == null ? "" : this.bpm), 327f, 183f, this.text);
        // icono de la serie (E / SX / nota)
        Bitmap bd = trimmed(this.badgeRes);
        if (bd != null) {
            float maxW = 92f;
            float maxH = 58f;
            float k = Math.min(maxW / bd.getWidth(), maxH / bd.getHeight());
            float bw = bd.getWidth() * k;
            float bh = bd.getHeight() * k;
            float cx = 22f + bw / 2f;
            float cy = 213f;
            c.save();
            c.translate(cx, cy);
            c.scale(this.badgeScaleX * this.badgeScale, this.badgeScale);
            this.rf.set(-bw / 2f, -bh / 2f, bw / 2f, bh / 2f);
            c.drawBitmap(bd, null, this.rf, this.paint);
            c.restore();
        }
        // nombre del ritmo
        this.text.setTypeface(this.medium);
        this.text.setLetterSpacing(0.03f);
        int a = Math.round(255 * this.nameAlpha);
        this.text.setColor((this.nameColor & 0x00ffffff) | (a << 24));
        String nm = this.styleName.toUpperCase(Locale.ROOT);
        float maxW = 345f;
        this.text.setTextSize(21f);
        float sz = 21f;
        while (sz > 12f && this.text.measureText(nm) > maxW) {
            sz -= 0.5f;
            this.text.setTextSize(sz);
        }
        c.drawText(ellipsize(nm, maxW), 125f, 224f, this.text);
        this.text.setLetterSpacing(0f);
    }

    private void drawRec(Canvas c) {
        fillRound(c, 484f, 162.5f, 768f, 254.5f, 7, this.grayShader, 0xff5d6e75);
        this.text.setTypeface(Typeface.DEFAULT);
        this.text.setTextAlign(Paint.Align.LEFT);
        this.text.setLetterSpacing(0.04f);
        this.text.setColor(0xffffffff);
        this.text.setTextSize(10.5f);
        c.drawText("List", 507f, 182f, this.text);
        this.text.setTextAlign(Paint.Align.RIGHT);
        c.drawText(this.recCount, 750f, 182f, this.text);
        Bitmap mic = bmp(R.drawable.ic_rec_mic);
        if (mic != null) {
            this.rf.set(505f, 192f, 547f, 234f);
            c.drawBitmap(mic, null, this.rf, this.paint);
        }
        this.text.setTypeface(Typeface.create(Typeface.MONOSPACE, Typeface.BOLD));
        this.text.setTextAlign(Paint.Align.LEFT);
        this.text.setLetterSpacing(0.03f);
        boolean has = this.recName != null;
        this.text.setColor(has ? 0xffffffff : 0xd0ffffff);
        String nm = has ? this.recName : "recording";
        float maxW = 182f;
        float sz = 22f;
        this.text.setTextSize(sz);
        while (sz > 11f && this.text.measureText(nm) > maxW) {
            sz -= 0.5f;
            this.text.setTextSize(sz);
        }
        c.drawText(ellipsize(nm, maxW), 575f, 223f, this.text);
        this.text.setLetterSpacing(0f);
    }

    private void drawParts(Canvas c) {
        for (int i = 0; i < 6; i++) {
            float x0 = PART_X0 + i * PART_STEP;
            boolean on = this.partOn[i];
            this.rf.set(x0, PART_Y0, x0 + PART_W, PART_Y1);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(0xff272727);
            c.drawRoundRect(this.rf, 4f, 4f, this.paint);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(1.1f);
            this.paint.setColor(0xff5f5d5a);
            this.rf.inset(0.55f, 0.55f);
            c.drawRoundRect(this.rf, 4f, 4f, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
            Bitmap ic = bmp(PART_ICON[i]);
            if (ic != null) {
                this.rf.set(x0 + 5f, 260.5f, x0 + 33f, 289f);
                this.paint.setAlpha(on ? 255 : 170);
                c.drawBitmap(ic, null, this.rf, this.paint);
                this.paint.setAlpha(255);
            }
            this.text.setTypeface(this.condensed);
            this.text.setTextAlign(Paint.Align.CENTER);
            this.text.setLetterSpacing(0.08f);
            this.text.setColor(on ? 0xffeeeeee : 0xff9a9a9a);
            this.text.setTextSize(12f);
            String[] t = PART_TEXT[i];
            float tx = x0 + 70f;
            if (t.length == 1) {
                c.drawText(t[0], tx, 279.5f, this.text);
            } else {
                c.drawText(t[0], tx, 271.5f, this.text);
                c.drawText(t[1], tx, 284f, this.text);
            }
            this.text.setLetterSpacing(0f);
            // punto: azul = suena, rojo = silenciada
            float dx = x0 + 111f;
            float dy = 275.5f;
            this.paint.setColor(0xff0a0a0a);
            c.drawCircle(dx, dy, 6.3f, this.paint);
            this.paint.setColor(on ? 0xff2f8dff : 0xffe5322d);
            c.drawCircle(dx, dy, 5f, this.paint);
            this.paint.setColor(on ? 0x99a8d2ff : 0x99ff9d96);
            c.drawCircle(dx - 1.5f, dy - 1.6f, 1.6f, this.paint);
        }
    }

    private void drawPressed(Canvas c) {
        if (this.pressed == R_NONE) {
            return;
        }
        regionRect(this.pressed, this.rf);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(0x38ffffff);
        c.drawRoundRect(this.rf, 6f, 6f, this.paint);
    }

    private String fit(String s, float maxW, float size, float minSize) {
        if (s == null) {
            return "";
        }
        float sz = size;
        this.text.setTextSize(sz);
        while (sz > minSize && this.text.measureText(s) > maxW) {
            sz -= 0.5f;
            this.text.setTextSize(sz);
        }
        return ellipsize(s, maxW);
    }

    private String ellipsize(String s, float maxW) {
        if (this.text.measureText(s) <= maxW) {
            return s;
        }
        int n = s.length();
        while (n > 1 && this.text.measureText(s, 0, n) + this.text.measureText("…") > maxW) {
            n--;
        }
        return s.substring(0, n) + "…";
    }

    // ---------------------------------------------------------------- toque
    private void regionRect(int r, RectF out) {
        if (r >= R_VOICE && r < R_VOICE + 4) {
            int i = r - R_VOICE;
            out.set(Math.max(2f, CELL_X0[i] + 2f), 3.5f, Math.min(768f, CELL_X1[i]), 122f);
        } else if (r >= R_CHIP && r < R_CHIP + 4) {
            float cl = BAN_L[r - R_CHIP] + 3f;
            out.set(cl, 127f, cl + 60f, 151f);
        } else if (r == R_STYLE) {
            out.set(4f, 162.5f, 478f, 254.5f);
        } else if (r == R_REC) {
            out.set(484f, 162.5f, 768f, 254.5f);
        } else if (r >= R_PART && r < R_PART + 6) {
            float x0 = PART_X0 + (r - R_PART) * PART_STEP;
            out.set(x0, PART_Y0, x0 + PART_W, PART_Y1);
        } else {
            out.setEmpty();
        }
    }

    private int hit(float x, float y) {
        if (y >= 255f && y <= 295f) {
            int i = (int) ((x - PART_X0) / PART_STEP);
            if (i >= 0 && i < 6) {
                return R_PART + i;
            }
            return R_NONE;
        }
        if (y >= 159f && y < 255f) {
            if (x < 481f) {
                return R_STYLE;
            }
            return R_REC;
        }
        if (y < 159f) {
            int cell = 3;
            for (int i = 0; i < 4; i++) {
                if (x < CELL_X1[i]) {
                    cell = i;
                    break;
                }
            }
            if (y >= 123f && x >= BAN_L[cell] - 4f && x <= BAN_L[cell] + 95f) {
                return R_CHIP + cell;
            }
            return R_VOICE + cell;
        }
        return R_NONE;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float w = getWidth();
        float h = getHeight();
        float s = Math.min(w / MW, h / MH);
        float ox = (w - MW * s) / 2f;
        float oy = (h - MH * s) / 2f;
        float mx = (e.getX() - ox) / s;
        float my = (e.getY() - oy) / s;
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.downRegion = hit(mx, my);
                this.downX = e.getX();
                this.downY = e.getY();
                this.longFired = false;
                this.pressed = this.downRegion;
                invalidate();
                if (this.downRegion != R_NONE) {
                    this.handler.postDelayed(this.longPress, ViewConfiguration.getLongPressTimeout());
                    return true;
                }
                return false;
            case MotionEvent.ACTION_MOVE: {
                float slop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
                if (Math.abs(e.getX() - this.downX) > slop || Math.abs(e.getY() - this.downY) > slop) {
                    cancelPress();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                this.handler.removeCallbacks(this.longPress);
                int r = this.downRegion;
                boolean fired = this.longFired;
                this.downRegion = R_NONE;
                this.pressed = R_NONE;
                invalidate();
                if (r != R_NONE && !fired && this.listener != null) {
                    click(r);
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL:
                cancelPress();
                return true;
            default:
                return true;
        }
    }

    private void cancelPress() {
        this.handler.removeCallbacks(this.longPress);
        this.downRegion = R_NONE;
        this.pressed = R_NONE;
        invalidate();
    }

    private void click(int r) {
        if (r >= R_VOICE && r < R_VOICE + 4) {
            this.listener.onVoicePick(r - R_VOICE);
        } else if (r >= R_CHIP && r < R_CHIP + 4) {
            this.listener.onVoiceToggle(r - R_CHIP);
        } else if (r == R_STYLE) {
            this.listener.onStyle();
        } else if (r == R_REC) {
            this.listener.onRec();
        } else if (r >= R_PART && r < R_PART + 6) {
            this.listener.onPart(r - R_PART);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        this.handler.removeCallbacks(this.longPress);
        super.onDetachedFromWindow();
    }
}
