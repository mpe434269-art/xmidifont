package net.duceng.xmidi.widgets;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;

/**
 * Tecla de panel estilo Yamaha SX: boton gris oscuro con esquinas redondeadas, un LED alargado arriba
 * (apagado / azul / naranja) y la etiqueta abajo (I, II, III, A, B, C, D, simbolo de Break, SUSTAIN...).
 * Estilos: STYLE_TALL (cuadrado alto), STYLE_WIDE (ancho, sin etiqueta: Auto Fill y Fade) y STYLE_PILL
 * (pastilla ovalada con LED: Sync Start y Start/Stop).
 */
public class KeyPad extends View {
    public static final int LED_OFF = 0;
    public static final int LED_BLUE = 1;
    public static final int LED_ORANGE = 2;

    public static final int STYLE_TALL = 0;
    public static final int STYLE_WIDE = 1;
    public static final int STYLE_PILL = 2;

    public static final int ICON_NONE = 0;
    public static final int ICON_BREAK = 1;
    public static final int ICON_PLAY = 2;

    // colores (gris, estilo SX700)
    private static final int BODY_TOP = 0xff5b5e63;
    private static final int BODY_BOT = 0xff323437;
    private static final int BODY_TOP_PRESSED = 0xff7a7d83;
    private static final int BODY_BOT_PRESSED = 0xff45484c;
    private static final int EDGE = 0xff7d8086;
    private static final int LABEL = 0xffc6c9ce;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF body = new RectF();
    private final RectF led = new RectF();
    private String label = "";
    private int style = STYLE_TALL;
    private int icon = ICON_NONE;
    private int ledState = -1;
    private float ledScale = 1f;
    private float labelAlpha = 1f;
    private ValueAnimator flash;

    public KeyPad(Context context) {
        this(context, null);
    }

    public KeyPad(Context context, AttributeSet attrs) {
        super(context, attrs);
        setClickable(true);
        this.text.setTypeface(Typeface.DEFAULT_BOLD);
        this.text.setTextAlign(Paint.Align.CENTER);
        setOnTouchListener(new OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(70).start();
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(160).setInterpolator(new OvershootInterpolator(2f)).start();
                }
                return false;
            }
        });
        setLed(LED_BLUE);
    }

    public void setStyle(int style) {
        this.style = style;
        invalidate();
    }

    public void setIcon(int icon) {
        this.icon = icon;
        invalidate();
    }

    public void setLabel(CharSequence t) {
        this.label = t == null ? "" : t.toString();
        invalidate();
    }

    /** Se mantiene por compatibilidad: el tamaño de la letra se calcula con el tamaño del boton. */
    public void setLabelSize(float sp) {
    }

    public void setLed(int state) {
        if (state == this.ledState) {
            return;
        }
        boolean first = this.ledState == -1;
        this.ledState = state;
        if (this.flash != null) {
            this.flash.cancel();
        }
        if (state != LED_OFF && !first) {
            // destello de encendido: el LED "late" al activarse
            this.flash = ValueAnimator.ofFloat(1.35f, 1f);
            this.flash.setDuration(220);
            this.flash.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator va) {
                    KeyPad.this.ledScale = (Float) va.getAnimatedValue();
                    invalidate();
                }
            });
            this.flash.start();
        } else {
            this.ledScale = 1f;
        }
        invalidate();
    }

    public int getLed() {
        return this.ledState;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.labelAlpha = enabled ? 1f : 0.4f;
        if (!enabled) {
            setLed(LED_OFF);
        }
        invalidate();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float m = 1.5f * getResources().getDisplayMetrics().density;
        float w = getWidth() - 2 * m;
        float h = getHeight() - 2 * m;
        if (w <= 0 || h <= 0) {
            return;
        }
        float bw;
        float bh;
        if (this.style == STYLE_PILL) {
            bw = Math.min(w, h * 2.6f);
            bh = h;
        } else if (this.style == STYLE_WIDE) {
            bw = Math.min(w, h * 1.4f);
            bh = h;
        } else {
            bw = Math.min(w, h * 0.95f);
            bh = h;
        }
        float l = (getWidth() - bw) / 2f;
        float t = (getHeight() - bh) / 2f;
        this.body.set(l, t, l + bw, t + bh);
        boolean pr = isPressed() && isEnabled();
        float alpha = isEnabled() ? 1f : 0.55f;
        if (this.style == STYLE_PILL) {
            drawPill(c, bw, bh, pr, alpha);
            return;
        }
        float rad = Math.min(bw, bh) * 0.2f;
        // cuerpo
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(new LinearGradient(0, t, 0, t + bh, pr ? BODY_TOP_PRESSED : BODY_TOP, pr ? BODY_BOT_PRESSED : BODY_BOT, Shader.TileMode.CLAMP));
        this.paint.setAlpha(Math.round(255 * alpha));
        c.drawRoundRect(this.body, rad, rad, this.paint);
        this.paint.setShader(null);
        // borde
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(Math.max(1.2f, bw * 0.03f));
        this.paint.setColor(EDGE);
        this.paint.setAlpha(Math.round(255 * alpha));
        RectF e = new RectF(this.body);
        e.inset(this.paint.getStrokeWidth() / 2f, this.paint.getStrokeWidth() / 2f);
        c.drawRoundRect(e, rad, rad, this.paint);
        // brillo suave arriba
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(0x14ffffff);
        RectF sh = new RectF(l + bw * 0.06f, t + bh * 0.03f, l + bw * 0.94f, t + bh * 0.42f);
        c.drawRoundRect(sh, rad * 0.8f, rad * 0.8f, this.paint);
        // LED
        float lw = bw * 0.76f;
        float lh = Math.max(bh * 0.17f, 6f);
        float lt = t + bh * 0.10f;
        this.led.set(l + (bw - lw) / 2f, lt, l + (bw + lw) / 2f, lt + lh);
        drawLed(c, this.led);
        // etiqueta
        if (this.label.length() > 0 || this.icon != ICON_NONE) {
            drawLabel(c, l, t, bw, bh);
        }
    }

    private void drawPill(Canvas c, float bw, float bh, boolean pressed, float alpha) {
        float rad = bh / 2f;
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(new LinearGradient(0, this.body.top, 0, this.body.bottom, pressed ? 0xff3b3e42 : 0xff2a2c2f, 0xff17181a, Shader.TileMode.CLAMP));
        this.paint.setAlpha(Math.round(255 * alpha));
        c.drawRoundRect(this.body, rad, rad, this.paint);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(Math.max(1.2f, bh * 0.05f));
        this.paint.setColor(0xff8a8d92);
        this.paint.setAlpha(Math.round(255 * alpha));
        RectF e = new RectF(this.body);
        e.inset(this.paint.getStrokeWidth() / 2f, this.paint.getStrokeWidth() / 2f);
        c.drawRoundRect(e, rad, rad, this.paint);
        float ins = bh * 0.2f;
        this.led.set(this.body.left + ins * 1.4f, this.body.top + ins, this.body.right - ins * 1.4f, this.body.bottom - ins);
        drawLed(c, this.led);
        if (this.icon == ICON_PLAY) {
            drawPlayIcon(c, this.body.centerX(), this.body.centerY(), bh * 0.36f);
        }
    }

    private void drawLed(Canvas c, RectF r) {
        float cx = r.centerX();
        float cy = r.centerY();
        float sc = this.ledScale;
        RectF q = new RectF(cx - r.width() / 2f * sc, cy - r.height() / 2f * sc, cx + r.width() / 2f * sc, cy + r.height() / 2f * sc);
        float rad = q.height() / 2f;
        int top;
        int bot;
        int rim;
        if (this.ledState == LED_BLUE) {
            top = 0xff74cdff;
            bot = 0xff1b8be6;
            rim = 0xff9fe0ff;
        } else if (this.ledState == LED_ORANGE) {
            top = 0xffffb866;
            bot = 0xffee6a10;
            rim = 0xffffcb94;
        } else {
            top = 0xff191c1f;
            bot = 0xff0a0c0e;
            rim = 0xff2e3236;
        }
        float a = isEnabled() ? 1f : 0.6f;
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(new LinearGradient(0, q.top, 0, q.bottom, top, bot, Shader.TileMode.CLAMP));
        this.paint.setAlpha(Math.round(255 * a));
        c.drawRoundRect(q, rad, rad, this.paint);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(Math.max(1f, q.height() * 0.1f));
        this.paint.setColor(rim);
        this.paint.setAlpha(Math.round(255 * a));
        q.inset(this.paint.getStrokeWidth() / 2f, this.paint.getStrokeWidth() / 2f);
        c.drawRoundRect(q, rad, rad, this.paint);
        this.paint.setStyle(Paint.Style.FILL);
    }

    private void drawLabel(Canvas c, float l, float t, float bw, float bh) {
        this.text.setColor(LABEL);
        this.text.setAlpha(Math.round(255 * this.labelAlpha));
        float cx = l + bw / 2f;
        float areaTop = t + bh * 0.34f;
        float areaH = bh * 0.60f;
        if (this.icon == ICON_BREAK) {
            drawBreakIcon(c, cx, areaTop + areaH * 0.5f, bh * 0.30f);
            return;
        }
        String[] lines = this.label.split("\n");
        boolean single = lines.length == 1 && this.label.length() <= 3;
        float size = single ? bh * 0.36f : bh * 0.145f;
        this.text.setTextSize(size);
        float maxW = bw * 0.86f;
        for (String ln : lines) {
            while (size > 5f && this.text.measureText(ln) > maxW) {
                size -= 0.5f;
                this.text.setTextSize(size);
            }
        }
        float lineH = size * 1.12f;
        float total = lineH * lines.length;
        float y = areaTop + (areaH - total) / 2f + size * 0.82f;
        for (int i = 0; i < lines.length; i++) {
            c.drawText(lines[i], cx, y + i * lineH, this.text);
        }
    }

    /** Simbolo de BREAK: pausa (dos barras) con un pequeño corte, como un "silencio" entre compases. */
    private void drawBreakIcon(Canvas c, float cx, float cy, float s) {
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(LABEL);
        this.paint.setAlpha(Math.round(255 * this.labelAlpha));
        float bwid = s * 0.34f;
        float gap = s * 0.30f;
        float hh = s * 1.15f;
        RectF a = new RectF(cx - gap / 2f - bwid, cy - hh / 2f, cx - gap / 2f, cy + hh / 2f);
        RectF b = new RectF(cx + gap / 2f, cy - hh / 2f, cx + gap / 2f + bwid, cy + hh / 2f);
        c.drawRoundRect(a, bwid * 0.3f, bwid * 0.3f, this.paint);
        c.drawRoundRect(b, bwid * 0.3f, bwid * 0.3f, this.paint);
        this.paint.setAlpha(255);
    }

    private void drawPlayIcon(Canvas c, float cx, float cy, float s) {
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(0xffcfd2d6);
        android.graphics.Path p = new android.graphics.Path();
        p.moveTo(cx - s * 0.45f, cy - s * 0.6f);
        p.lineTo(cx + s * 0.6f, cy);
        p.lineTo(cx - s * 0.45f, cy + s * 0.6f);
        p.close();
        c.drawPath(p, this.paint);
    }
}
