package net.duceng.xmidi.widgets;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import net.duceng.xsynth.R;

/**
 * Panel AUDIO (imagen del usuario) con botones tactiles: play/pausa, anterior, siguiente y volumen - / +.
 * Las zonas tactiles estan definidas sobre la imagen original (443 x 300).
 */
public class AudioPanelView extends View {
    public interface Listener {
        void onPlayPause();

        void onPrevious();

        void onNext();

        void onVolumeDown();

        void onVolumeUp();
    }

    private static final float IMG_W = 443f;
    private static final float IMG_H = 300f;
    // zonas (izq, arriba, der, abajo) en pixeles de la imagen
    private static final float[][] BUTTONS = {
            {156, 145, 234, 180}, // 0 play/pausa
            {256, 145, 334, 180}, // 1 anterior
            {356, 145, 434, 180}, // 2 siguiente
            {186, 218, 266, 253}, // 3 volumen -
            {286, 218, 366, 253}, // 4 volumen +
    };

    private final Bitmap bmp;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix matrix = new Matrix();
    private final RectF tmp = new RectF();
    private float scale = 1f;
    private float offX = 0f;
    private float offY = 0f;
    private int pressed = -1;
    private boolean playing = false;
    private String time = "0:00";
    private int level = 8;
    private int levelMax = 10;
    private Listener listener;

    public AudioPanelView(Context c) {
        super(c);
        this.bmp = BitmapFactory.decodeResource(c.getResources(), R.drawable.panel_audio);
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setState(boolean playing, String time, int level, int levelMax) {
        if (this.playing == playing && this.level == level && this.levelMax == levelMax && this.time.equals(time)) {
            return;
        }
        this.playing = playing;
        this.time = time;
        this.level = level;
        this.levelMax = levelMax;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        this.scale = Math.min(w / IMG_W, h / IMG_H);
        this.offX = (w - IMG_W * this.scale) / 2f;
        this.offY = (h - IMG_H * this.scale) / 2f;
        this.matrix.reset();
        this.matrix.postScale(this.scale, this.scale);
        this.matrix.postTranslate(this.offX, this.offY);
    }

    private float sx(float x) {
        return this.offX + x * this.scale;
    }

    private float sy(float y) {
        return this.offY + y * this.scale;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (this.bmp != null) {
            canvas.drawBitmap(this.bmp, this.matrix, this.paint);
        }
        // LED del boton play cuando suena
        if (this.playing) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(0x556a6aff);
            this.tmp.set(sx(176), sy(144), sx(212), sy(162));
            canvas.drawRoundRect(this.tmp, 4 * this.scale, 4 * this.scale, this.paint);
            this.paint.setColor(0xff7d7dff);
            this.tmp.set(sx(181), sy(148), sx(207), sy(158));
            canvas.drawRoundRect(this.tmp, 3 * this.scale, 3 * this.scale, this.paint);
        }
        // boton pulsado
        if (this.pressed >= 0) {
            float[] b = BUTTONS[this.pressed];
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(0x55ffffff);
            this.tmp.set(sx(b[0]), sy(b[1]), sx(b[2]), sy(b[3]));
            canvas.drawRoundRect(this.tmp, 5 * this.scale, 5 * this.scale, this.paint);
        }
        // textos
        this.paint.setTypeface(Typeface.DEFAULT_BOLD);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(0xffd9d9d9);
        this.paint.setTextAlign(Paint.Align.RIGHT);
        this.paint.setTextSize(11f * this.scale);
        canvas.drawText("VOLUMEN", sx(124), sy(240), this.paint);
        this.paint.setTextAlign(Paint.Align.LEFT);
        this.paint.setColor(0xffffcf5a);
        this.paint.setTextSize(12f * this.scale);
        canvas.drawText(this.level + "/" + this.levelMax, sx(372), sy(240), this.paint);
        this.paint.setTextAlign(Paint.Align.CENTER);
        this.paint.setColor(this.playing ? 0xff5eead4 : 0xffb8bec8);
        this.paint.setTextSize(22f * this.scale);
        canvas.drawText(this.time, sx(IMG_W / 2f), sy(52), this.paint);
        this.paint.setTypeface(Typeface.DEFAULT);
    }

    private int hit(float x, float y) {
        float ix = (x - this.offX) / this.scale;
        float iy = (y - this.offY) / this.scale;
        int best = -1;
        float bestD = 1e9f;
        for (int i = 0; i < BUTTONS.length; i++) {
            float[] b = BUTTONS[i];
            // zona un poco mas grande que el dibujo para dedos
            if (ix >= b[0] - 8 && ix <= b[2] + 8 && iy >= b[1] - 14 && iy <= b[3] + 14) {
                float cx = (b[0] + b[2]) / 2f;
                float cy = (b[1] + b[3]) / 2f;
                float d = (ix - cx) * (ix - cx) + (iy - cy) * (iy - cy);
                if (d < bestD) {
                    bestD = d;
                    best = i;
                }
            }
        }
        return best;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                this.pressed = hit(e.getX(), e.getY());
                invalidate();
                return this.pressed >= 0;
            case MotionEvent.ACTION_MOVE:
                if (this.pressed >= 0 && hit(e.getX(), e.getY()) != this.pressed) {
                    this.pressed = -1;
                    invalidate();
                }
                return true;
            case MotionEvent.ACTION_UP:
                int p = this.pressed;
                this.pressed = -1;
                invalidate();
                if (p >= 0 && hit(e.getX(), e.getY()) == p && this.listener != null) {
                    switch (p) {
                        case 0:
                            this.listener.onPlayPause();
                            break;
                        case 1:
                            this.listener.onPrevious();
                            break;
                        case 2:
                            this.listener.onNext();
                            break;
                        case 3:
                            this.listener.onVolumeDown();
                            break;
                        default:
                            this.listener.onVolumeUp();
                            break;
                    }
                    performClick();
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                this.pressed = -1;
                invalidate();
                return true;
            default:
                return true;
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}
