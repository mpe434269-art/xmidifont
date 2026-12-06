package net.duceng.xmidi.widgets;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import net.duceng.xsynth.R;

/* JADX INFO: loaded from: classes2.dex */
public class KeyPad extends LinearLayout {
    public static final int LED_BLUE = 1;
    public static final int LED_OFF = 0;
    public static final int LED_ORANGE = 2;
    private final TextView label;
    private final ImageView led;
    private int ledState;

    public KeyPad(Context context) {
        this(context, null);
    }

    public KeyPad(Context context, AttributeSet attrs) {
        super(context, attrs);
        setOrientation(1);
        setGravity(1);
        setBackgroundResource(R.drawable.bg_keycap);
        setClickable(true);
        setOnTouchListener(new View.OnTouchListener() { // from class: net.duceng.xmidi.widgets.KeyPad.1
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == 0) {
                    v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(70L).start();
                    return false;
                }
                if (a == 1 || a == 3) {
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160L).setInterpolator(new OvershootInterpolator(2.0f)).start();
                    return false;
                }
                return false;
            }
        });
        setPadding(dp(3), dp(5), dp(3), dp(3));
        this.led = new ImageView(context);
        this.led.setImageResource(R.drawable.led_state);
        this.led.setScaleType(ImageView.ScaleType.FIT_XY);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(22), dp(7));
        lp.bottomMargin = dp(3);
        lp.gravity = 1;
        addView(this.led, lp);
        this.label = new TextView(context);
        this.label.setGravity(17);
        this.label.setTextColor(getResources().getColor(R.color.gold));
        this.label.setTextSize(2, 14.0f);
        this.label.setTypeface(Typeface.DEFAULT_BOLD);
        addView(this.label, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        this.ledState = -1;
        setLed(1);
    }

    private int dp(int v) {
        return (int) ((v * getResources().getDisplayMetrics().density) + 0.5f);
    }

    public void setLabel(CharSequence text) {
        this.label.setText(text);
    }

    public void setLabelSize(float sp) {
        this.label.setTextSize(2, sp);
    }

    public void setLed(int state) {
        if (state == this.ledState) {
            return;
        }
        this.ledState = state;
        this.led.setImageLevel(state);
        this.led.animate().cancel();
        if (state != 0) {
            this.led.setScaleX(1.5f);
            this.led.setScaleY(1.8f);
            this.led.animate().scaleX(1.0f).scaleY(1.0f).setDuration(220L).start();
            this.label.animate().cancel();
            this.label.setAlpha(0.6f);
            this.label.animate().alpha(isEnabled() ? 1.0f : 0.3f).setDuration(220L).start();
        }
    }

    public int getLed() {
        return this.ledState;
    }

    @Override // android.view.View
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        this.label.setAlpha(enabled ? 1.0f : 0.3f);
        if (!enabled) {
            setLed(0);
        }
    }
}
