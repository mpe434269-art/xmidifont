package net.duceng.xmidi.util;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathEffect;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.List;
import net.duceng.midi.EventChannel;

/* JADX INFO: loaded from: classes6.dex */
public class Rhythm {
    protected int id = 0;
    protected byte beat = (byte) 4;
    protected byte durs = (byte) 4;
    protected ArrayList<RChord> chords = new ArrayList<>();

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public byte getBeat() {
        return this.beat;
    }

    public void setBeat(byte beat) {
        this.beat = beat;
    }

    public byte getDurs() {
        return this.durs;
    }

    public void setDurs(byte durs) {
        this.durs = durs;
    }

    public ArrayList<RChord> getChords() {
        return this.chords;
    }

    public RChord getChord(int i) {
        return this.chords.get(i);
    }

    public RChord addChord() {
        RChord c = new RChord();
        this.chords.add(c);
        return c;
    }

    public List<EventChannel> getNotes(Chords.Chord chord) {
        int tickAdd2;
        ArrayList<EventChannel> notes = new ArrayList<>();
        int totalTick = this.beat * 480;
        int durTick = totalTick / this.durs;
        int tick = 0;
        ArrayList<EventChannel> notesTmp = new ArrayList<>();
        for (RChord rchord : this.chords) {
            if (rchord.keep) {
                tick += rchord.dur * durTick;
            } else {
                for (EventChannel note : notesTmp) {
                    notes.add(new EventChannel(tick, (byte) 8, (byte) 0, note.getValue1(), (byte) 0));
                }
                notesTmp.clear();
                if (rchord.mod == 1) {
                    tickAdd2 = 5;
                } else {
                    int tickAdd = rchord.mod;
                    tickAdd2 = tickAdd == 2 ? 40 : 0;
                }
                for (int i = 0; i < rchord.chord.length; i++) {
                    EventChannel e = new EventChannel(tick + (tickAdd2 * i), (byte) 9, (byte) 0, chord.gnotes[6 - rchord.chord[i]], (byte) 80);
                    notes.add(e);
                    notesTmp.add(e);
                }
                int i2 = rchord.dur;
                tick += i2 * durTick;
            }
        }
        for (EventChannel note2 : notesTmp) {
            notes.add(new EventChannel(tick, (byte) 8, (byte) 0, note2.getValue1(), (byte) 0));
        }
        return notes;
    }

    public void draw(Canvas canvas, int w, int h) {
        RChord curr;
        int i;
        RChord curr2;
        int c;
        int lx3;
        Rhythm rhythm = this;
        Paint paint = new Paint();
        int i2 = 1;
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.argb(255, 144, 144, 144));
        int[] ly = {(h * 10) / 48, (h * 15) / 48, (h * 20) / 48, (h * 25) / 48, (h * 30) / 48, (h * 35) / 48};
        int lh = (h * 5) / 48;
        int lx1 = (w * 8) / 96;
        int dur_x = (w * 88) / 96;
        int dur_len2 = ((w * 80) / 96) / rhythm.chords.size();
        int dur_x2 = lx1 + (dur_len2 / 2);
        int beat_durs = rhythm.durs / rhythm.beat;
        for (int i3 = 0; i3 < 6; i3++) {
            canvas.drawLine(lx1, ly[i3], dur_x, ly[i3], paint);
        }
        canvas.drawLine(lx1, ly[0], lx1, ly[5], paint);
        canvas.drawLine(dur_x, ly[0], dur_x, ly[5], paint);
        int dur_x3 = dur_x2;
        int dur_n = 0;
        int dur_x4 = dur_x;
        int dur_len3 = dur_len2;
        int dur_x5 = 0;
        int dur_len4 = 0;
        while (dur_len4 < rhythm.chords.size()) {
            RChord curr3 = rhythm.chords.get(dur_len4);
            RChord prev = dur_len4 > 0 ? rhythm.chords.get(dur_len4 - 1) : null;
            RChord prev2 = prev;
            RChord rChord = dur_len4 < rhythm.chords.size() + (-1) ? rhythm.chords.get(dur_len4 + 1) : null;
            if (curr3.keep) {
                curr3.chord = prev2.chord;
                curr3.mod = prev2.mod;
            }
            int lmax = Math.max((int) curr3.chord[0], (int) curr3.chord[curr3.chord.length - i2]);
            int lmin = Math.min((int) curr3.chord[0], (int) curr3.chord[curr3.chord.length - i2]);
            if (curr3.keep) {
                canvas.drawArc(new RectF(dur_x3 - dur_len3, ly[lmin - 1] - ((dur_len3 * 2) / 3), dur_x3, ly[lmin - 1] + ((dur_len3 * 1) / 3)), 195.0f, 150.0f, false, paint);
            }
            int dur_len5 = dur_len3;
            int dur_x6 = dur_x4;
            int dur_x7 = dur_x3;
            int c2 = 0;
            while (true) {
                curr = curr3;
                if (c2 >= curr.chord.length) {
                    break;
                }
                Rhythm rhythm2 = rhythm;
                int lx2 = lx1;
                int dur_x8 = dur_x2;
                if (curr.mod == 0) {
                    int dur_x9 = dur_x7;
                    lx3 = dur_x9;
                    c = c2;
                    canvas.drawLine(dur_x9 - (lh / 2), ly[curr.chord[c2] - 1] - (lh / 2), (lh / 2) + dur_x9, ly[curr.chord[c2] - 1] + (lh / 2), paint);
                    canvas.drawLine(lx3 - (lh / 2), ly[curr.chord[c] - 1] + (lh / 2), (lh / 2) + lx3, ly[curr.chord[c] - 1] - (lh / 2), paint);
                    curr2 = curr;
                } else {
                    int c3 = c2;
                    int lx4 = dur_x7;
                    if (curr.mod != 1) {
                        i = 2;
                        if (curr.mod != 2) {
                            c2 = c3;
                            curr3 = curr;
                        }
                        curr2 = curr3;
                        c = c2;
                        lx3 = lx4;
                    } else {
                        i = 2;
                    }
                    if (curr.mod == i) {
                        float[] fArr = new float[i];
                        // fill-array-data instruction
                        fArr[0] = 4.0f;
                        fArr[1] = 4.0f;
                        PathEffect effects = new DashPathEffect(fArr, 0.0f);
                        paint.setPathEffect(effects);
                        Path p = new Path();
                        p.moveTo(lx4, ly[lmin - 1] - 1);
                        p.lineTo(lx4, ly[lmax - 1] + 1);
                        canvas.drawPath(p, paint);
                        paint.setPathEffect(null);
                    } else {
                        int c4 = ly[lmax - 1] + 1;
                        canvas.drawLine(lx4, ly[lmin - 1] - 1, lx4, c4, paint);
                    }
                    if (curr3.chord[0] > curr3.chord[curr3.chord.length - 1]) {
                        canvas.drawLine(lx4 - (lh / 2), (ly[lmin - 1] - 1) + (lh / 2), lx4, ly[lmin - 1] - 1, paint);
                        canvas.drawLine(lx4, ly[lmin - 1] - 1, (lh / 2) + lx4, (ly[lmin - 1] - 1) + (lh / 2), paint);
                    } else {
                        canvas.drawLine(lx4 - (lh / 2), (ly[lmax - 1] + 1) - (lh / 2), lx4, ly[lmax - 1] + 1, paint);
                        canvas.drawLine(lx4, ly[lmax - 1] + 1, (lh / 2) + lx4, (ly[lmax - 1] + 1) - (lh / 2), paint);
                    }
                    curr2 = curr3;
                    c = c2;
                    lx3 = lx4;
                }
                c2 = c + 1;
                dur_x7 = lx3;
                curr3 = curr2;
                dur_len5 = dur_len5;
                dur_x6 = dur_x6;
                lx1 = lx2;
                dur_x2 = dur_x8;
                rhythm = rhythm2;
                prev = prev;
            }
            int lx5 = dur_x6;
            int dur_len6 = dur_len5;
            int lx6 = dur_x7;
            int lx7 = lx1;
            int dur_x10 = dur_x2;
            canvas.drawLine(lx6, ly[lmax - 1] + ((lh * 2) / 3), lx6, ly[5] + lh, paint);
            dur_n += curr.dur;
            if (curr.dur < beat_durs) {
                if (dur_n % beat_durs != 0) {
                    if (dur_len4 < rhythm.chords.size() - 1) {
                        if (rChord.dur <= beat_durs) {
                            canvas.drawLine(lx6, ly[5] + lh, lx6 + dur_len6, ly[5] + lh, paint);
                            if (curr.dur * 2 < beat_durs) {
                                if (curr.dur != rChord.dur) {
                                    if (curr.dur < rChord.dur) {
                                        canvas.drawLine(lx6, (ly[5] + lh) - ((lh * 2) / 5), (dur_len6 / 3) + lx6, (ly[5] + lh) - ((lh * 2) / 5), paint);
                                    }
                                } else {
                                    canvas.drawLine(lx6, (ly[5] + lh) - ((lh * 2) / 5), lx6 + dur_len6, (ly[5] + lh) - ((lh * 2) / 5), paint);
                                }
                            }
                            dur_x5 = 1;
                        } else {
                            canvas.drawLine(lx6, ly[5] + lh, (lh / 2) + lx6, (ly[5] + lh) - (lh / 2), paint);
                            if (curr.dur * 2 < beat_durs) {
                                canvas.drawLine(lx6, (ly[5] + lh) - ((lh * 2) / 5), (lh / 2) + lx6, ((ly[5] + lh) - (lh / 2)) - ((lh * 2) / 5), paint);
                            }
                        }
                    }
                } else {
                    if (dur_x5 == 0) {
                        canvas.drawLine(lx6, ly[5] + lh, (lh / 2) + lx6, (ly[5] + lh) - (lh / 2), paint);
                        if (curr.dur * 2 < beat_durs) {
                            canvas.drawLine(lx6, (ly[5] + lh) - ((lh * 2) / 5), (lh / 2) + lx6, ((ly[5] + lh) - (lh / 2)) - ((lh * 2) / 5), paint);
                        }
                    } else if (curr.dur * 2 < beat_durs && curr.dur < prev.dur) {
                        canvas.drawLine(lx6, (ly[5] + lh) - ((lh * 2) / 5), lx6 - (dur_len6 / 3), (ly[5] + lh) - ((lh * 2) / 5), paint);
                    }
                    dur_x5 = 0;
                }
            }
            dur_x3 = lx6 + dur_len6;
            dur_len4++;
            dur_x4 = lx5;
            rhythm = this;
            dur_len3 = dur_len6;
            lx1 = lx7;
            dur_x2 = dur_x10;
            i2 = 1;
        }
    }

    public Bitmap getBitmap(int w, int h) {
        RChord curr;
        int i;
        int dur_x;
        int i2;
        int c;
        RChord curr2;
        Object obj;
        RChord curr3;
        Rhythm rhythm = this;
        Bitmap bitmap2 = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Paint paint = new Paint();
        Canvas canvas = new Canvas(bitmap2);
        paint.setAntiAlias(true);
        paint.setStyle(Paint.Style.STROKE);
        paint.setColor(Color.argb(255, 144, 144, 144));
        int[] ly = {(h * 10) / 48, (h * 15) / 48, (h * 20) / 48, (h * 25) / 48, (h * 30) / 48, (h * 35) / 48};
        int lh = (h * 5) / 48;
        int dur_x2 = (w * 8) / 96;
        int lx2 = (w * 88) / 96;
        int dur_len = ((w * 80) / 96) / rhythm.chords.size();
        int dur_x3 = dur_x2 + (dur_len / 2);
        int beat_durs = rhythm.durs / rhythm.beat;
        for (int i3 = 0; i3 < 6; i3++) {
            canvas.drawLine(dur_x2, ly[i3], lx2, ly[i3], paint);
        }
        int lx3 = lx2;
        canvas.drawLine(dur_x2, ly[0], dur_x2, ly[5], paint);
        canvas.drawLine(lx2, ly[0], lx2, ly[5], paint);
        int lx4 = lx2;
        int c2 = 0;
        int i4 = 0;
        int dur_x4 = dur_x3;
        int dur_n = 0;
        while (i4 < rhythm.chords.size()) {
            RChord curr4 = rhythm.chords.get(i4);
            RChord prev = i4 > 0 ? rhythm.chords.get(i4 - 1) : null;
            RChord rChord = i4 < rhythm.chords.size() + (-1) ? rhythm.chords.get(i4 + 1) : null;
            if (curr4.keep) {
                curr4.chord = prev.chord;
                curr4.mod = prev.mod;
            }
            int lx5 = lx4;
            int lmax = Math.max((int) curr4.chord[0], (int) curr4.chord[curr4.chord.length - 1]);
            int lmin = Math.min((int) curr4.chord[0], (int) curr4.chord[curr4.chord.length - 1]);
            if (curr4.keep) {
                float f = dur_x4 - dur_len;
                float f2 = ly[lmin - 1] - ((dur_len * 2) / 3);
                float f3 = dur_x4;
                int dur_x5 = ly[lmin - 1] + ((dur_len * 1) / 3);
                canvas.drawArc(new RectF(f, f2, f3, dur_x5), 195.0f, 150.0f, false, paint);
            }
            int c3 = 0;
            while (true) {
                curr = curr4;
                if (c3 >= curr.chord.length) {
                    break;
                }
                int i5 = c2;
                int c4 = c3;
                int lx6 = lx3;
                int lx1 = dur_x2;
                RChord prev2 = prev;
                if (curr.mod == 0) {
                    int dur_x6 = dur_x4;
                    dur_x = dur_x6;
                    canvas.drawLine(dur_x6 - (lh / 2), ly[curr.chord[c4] - 1] - (lh / 2), (lh / 2) + dur_x6, ly[curr.chord[c4] - 1] + (lh / 2), paint);
                    canvas.drawLine(dur_x - (lh / 2), ly[curr.chord[c4] - 1] + (lh / 2), (lh / 2) + dur_x, ly[curr.chord[c4] - 1] - (lh / 2), paint);
                    curr3 = curr;
                    c = c4;
                } else {
                    dur_x = dur_x4;
                    if (curr.mod != 1) {
                        i2 = 2;
                        if (curr.mod != 2) {
                            c = c4;
                        }
                        curr2 = curr;
                        curr3 = curr2;
                    } else {
                        i2 = 2;
                    }
                    if (curr.mod == i2) {
                        float[] fArr = new float[i2];
                        // fill-array-data instruction
                        fArr[0] = 2.0f;
                        fArr[1] = 3.0f;
                        PathEffect effects = new DashPathEffect(fArr, 1.0f);
                        paint.setPathEffect(effects);
                    }
                    c = c4;
                    curr2 = curr;
                    canvas.drawLine(dur_x, ly[lmin - 1] - 1, dur_x, ly[lmax - 1] + 1, paint);
                    if (curr2.mod != 2) {
                        obj = null;
                    } else {
                        obj = null;
                        paint.setPathEffect(null);
                    }
                    if (curr2.chord[0] > curr2.chord[curr2.chord.length - 1]) {
                        canvas.drawLine(dur_x - (lh / 2), (ly[lmin - 1] - 1) + (lh / 2), dur_x, ly[lmin - 1] - 1, paint);
                        canvas.drawLine(dur_x, ly[lmin - 1] - 1, (lh / 2) + dur_x, (ly[lmin - 1] - 1) + (lh / 2), paint);
                    } else {
                        canvas.drawLine(dur_x - (lh / 2), (ly[lmax - 1] + 1) - (lh / 2), dur_x, ly[lmax - 1] + 1, paint);
                        canvas.drawLine(dur_x, ly[lmax - 1] + 1, (lh / 2) + dur_x, (ly[lmax - 1] + 1) - (lh / 2), paint);
                    }
                    curr3 = curr2;
                }
                dur_x4 = dur_x;
                curr4 = curr3;
                i4 = i4;
                c3 = c + 1;
                bitmap2 = bitmap2;
                dur_x2 = lx1;
                prev = prev2;
                lx3 = lx6;
                c2 = i5;
            }
            Bitmap bitmap3 = bitmap2;
            int i6 = i4;
            int dur_x7 = dur_x4;
            int lx7 = lx3;
            int lx8 = dur_x2;
            canvas.drawLine(dur_x7, ly[lmax - 1] + ((lh * 2) / 5), dur_x7, ly[5] + lh, paint);
            dur_n += curr.dur;
            if (curr.dur >= beat_durs) {
                i = c2;
            } else {
                if (dur_n % beat_durs == 0) {
                    if (c2 == 0) {
                        canvas.drawLine(dur_x7, ly[5] + lh, (lh / 2) + dur_x7, (ly[5] + lh) - (lh / 2), paint);
                        if (curr.dur * 2 < beat_durs) {
                            canvas.drawLine(dur_x7, (ly[5] + lh) - ((lh * 2) / 5), (lh / 2) + dur_x7, ((ly[5] + lh) - (lh / 2)) - ((lh * 2) / 5), paint);
                        }
                    } else if (curr.dur * 2 < beat_durs && curr.dur < prev.dur) {
                        canvas.drawLine(dur_x7, (ly[5] + lh) - ((lh * 2) / 5), dur_x7 - (dur_len / 3), (ly[5] + lh) - ((lh * 2) / 5), paint);
                    }
                    c2 = 0;
                    i = c2;
                } else if (i6 >= this.chords.size() - 1) {
                    i = c2;
                } else {
                    RChord next = rChord;
                    if (next.dur <= beat_durs) {
                        canvas.drawLine(dur_x7, ly[5] + lh, dur_x7 + dur_len, ly[5] + lh, paint);
                        if (curr.dur * 2 < beat_durs) {
                            if (curr.dur == next.dur) {
                                canvas.drawLine(dur_x7, (ly[5] + lh) - ((lh * 2) / 5), dur_x7 + dur_len, (ly[5] + lh) - ((lh * 2) / 5), paint);
                            } else if (curr.dur < next.dur) {
                                canvas.drawLine(dur_x7, (ly[5] + lh) - ((lh * 2) / 5), (dur_len / 3) + dur_x7, (ly[5] + lh) - ((lh * 2) / 5), paint);
                            }
                        }
                        c2 = 1;
                        i = c2;
                    } else {
                        i = c2;
                        canvas.drawLine(dur_x7, ly[5] + lh, (lh / 2) + dur_x7, (ly[5] + lh) - (lh / 2), paint);
                        if (curr.dur * 2 < beat_durs) {
                            canvas.drawLine(dur_x7, (ly[5] + lh) - ((lh * 2) / 5), (lh / 2) + dur_x7, ((ly[5] + lh) - (lh / 2)) - ((lh * 2) / 5), paint);
                        }
                    }
                }
                dur_x4 = dur_x7 + dur_len;
                i4 = i6 + 1;
                lx4 = lx5;
                bitmap2 = bitmap3;
                rhythm = this;
                dur_x2 = lx8;
                lx3 = lx7;
            }
            c2 = i;
            dur_x4 = dur_x7 + dur_len;
            i4 = i6 + 1;
            lx4 = lx5;
            bitmap2 = bitmap3;
            rhythm = this;
            dur_x2 = lx8;
            lx3 = lx7;
        }
        return bitmap2;
    }

    private void initDefault() {
        this.id = 0;
        this.beat = (byte) 4;
        this.durs = (byte) 16;
        RChord c = new RChord((byte) 2, new byte[]{5});
        this.chords.add(c);
        RChord c2 = new RChord((byte) 1, new byte[]{3});
        this.chords.add(c2);
        RChord c3 = new RChord((byte) 1, new byte[]{2});
        this.chords.add(c3);
        RChord c4 = new RChord((byte) 1, new byte[0]);
        c4.keep = true;
        this.chords.add(c4);
        RChord c5 = new RChord((byte) 1, new byte[]{1});
        this.chords.add(c5);
        RChord c6 = new RChord((byte) 1, new byte[]{3});
        this.chords.add(c6);
        RChord c7 = new RChord((byte) 1, new byte[]{3, 2, 1});
        this.chords.add(c7);
        RChord c8 = new RChord((byte) 4, new byte[]{5, 4, 3, 2, 1});
        c8.mod = (byte) 2;
        this.chords.add(c8);
        RChord c9 = new RChord((byte) 2, new byte[]{6, 5, 4});
        c9.mod = (byte) 1;
        this.chords.add(c9);
        RChord c10 = new RChord((byte) 1, new byte[]{3, 2, 1});
        c10.mod = (byte) 1;
        this.chords.add(c10);
        RChord c11 = new RChord((byte) 1, new byte[]{1, 2, 3});
        c11.mod = (byte) 1;
        this.chords.add(c11);
    }

    public static Rhythm getDefault() {
        Rhythm rhythm = new Rhythm();
        rhythm.initDefault();
        return rhythm;
    }

    protected class RChord {
        protected byte[] chord;
        protected byte dur;
        protected boolean keep = false;
        protected byte mod = (byte) 0;

        protected RChord() {
        }

        protected RChord(byte d) {
            this.dur = d;
        }

        protected RChord(byte d, byte[] c) {
            this.dur = d;
            this.chord = c;
        }
    }
}
