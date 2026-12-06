package net.duceng.xmidi.widgets;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

/* JADX INFO: loaded from: classes2.dex */
public class TempoKnob extends View {
    private float acc;
    private float angle;
    private float lastY;
    private Listener listener;
    private final Paint paint;

    public interface Listener {
        void onDelta(int i);
    }

    public TempoKnob(Context c) {
        super(c);
        this.paint = new Paint(1);
        this.angle = 0.0f;
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    public void setBpm(int bpm) {
        this.angle = (((Math.max(40, Math.min(240, bpm)) - 40) / 200.0f) * 270.0f) - 135.0f;
        invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float cx = getWidth() / 2.0f;
        float cy = getHeight() / 2.0f;
        float r = Math.min(cx, cy) - 2.0f;
        if (r <= 0.0f) {
            return;
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(new RadialGradient(cx - (r / 3.0f), cy - (r / 3.0f), r * 1.4f, new int[]{-723724, -5723992, -12829636}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, this.paint);
        this.paint.setShader(null);
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(2.0f);
        this.paint.setColor(-15066598);
        canvas.drawCircle(cx, cy, r, this.paint);
        canvas.save();
        canvas.rotate(this.angle, cx, cy);
        this.paint.setStrokeWidth(Math.max(3.0f, r / 7.0f));
        this.paint.setStrokeCap(Paint.Cap.ROUND);
        this.paint.setColor(-14671840);
        canvas.drawLine(cx, cy - (0.25f * r), cx, cy - (0.8f * r), this.paint);
        canvas.restore();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getAction() & 255) {
            case 0:
                this.lastY = e.getY();
                this.acc = 0.0f;
                getParent().requestDisallowInterceptTouchEvent(true);
                break;
            case 2:
                this.acc += this.lastY - e.getY();
                this.lastY = e.getY();
                int steps = (int) (this.acc / 6.0f);
                if (steps != 0) {
                    this.acc -= steps * 6.0f;
                    if (this.listener != null) {
                        this.listener.onDelta(steps);
                    }
                }
                break;
        }
        return true;
    }
}
