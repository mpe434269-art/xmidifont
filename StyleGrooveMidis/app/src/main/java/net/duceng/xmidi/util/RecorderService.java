package net.duceng.xmidi.util;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.media.AudioFormat;
import android.media.AudioPlaybackCaptureConfiguration;
import android.media.AudioRecord;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Process;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.duceng.xsynth.R;
import net.duceng.xsynth.Synth;

/* JADX INFO: loaded from: classes6.dex */
public class RecorderService extends Service {
    public static final String ACTION_START = "net.duceng.xsynth.REC_START";
    public static final String ACTION_STOP = "net.duceng.xsynth.REC_STOP";
    private static final String CHANNEL = "rec";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_DATA = "data";
    private static final int KBPS = 256;
    private static final int SAMPLE_RATE = 44100;
    private MediaProjection projection;
    private AudioRecord record;
    private volatile boolean stopFlag = false;
    private Thread worker;
    public static volatile boolean running = false;
    public static volatile String lastFile = null;
    public static volatile String lastError = null;
    public static volatile Listener listener = null;

    public interface Listener {
        void onFinished(String str, String str2);
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf();
            return 2;
        }
        if (ACTION_STOP.equals(intent.getAction())) {
            stopRecording();
            return 2;
        }
        if (running) {
            return 2;
        }
        startForegroundCompat();
        try {
            begin(intent.getIntExtra(EXTRA_CODE, 0), (Intent) intent.getParcelableExtra(EXTRA_DATA));
        } catch (Throwable t) {
            finish(null, "No se pudo iniciar la grabacion: " + t.getMessage());
        }
        return 2;
    }

    private void startForegroundCompat() {
        NotificationManager nm = (NotificationManager) getSystemService("notification");
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Grabacion", 2));
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setContentTitle("Grabando audio de la app").setContentText("Toca el boton de grabar para terminar").setSmallIcon(R.drawable.ic_launcher).setOngoing(true);
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(4711, n, 32);
        } else {
            startForeground(4711, n);
        }
    }

    private void begin(int code, Intent data) throws Exception {
        if (Build.VERSION.SDK_INT < 29) {
            throw new IllegalStateException("Requiere Android 10 o superior");
        }
        MediaProjectionManager mgr = (MediaProjectionManager) getSystemService("media_projection");
        this.projection = mgr.getMediaProjection(code, data);
        if (this.projection == null) {
            throw new IllegalStateException("Permiso de captura denegado");
        }
        this.projection.registerCallback(new MediaProjection.Callback() { // from class: net.duceng.xmidi.util.RecorderService.1
            @Override // android.media.projection.MediaProjection.Callback
            public void onStop() {
                RecorderService.this.stopFlag = true;
            }
        }, new Handler(Looper.getMainLooper()));
        AudioPlaybackCaptureConfiguration cfg = new AudioPlaybackCaptureConfiguration.Builder(this.projection).addMatchingUsage(1).addMatchingUsage(14).addMatchingUsage(0).addMatchingUid(Process.myUid()).build();
        AudioFormat fmt = new AudioFormat.Builder().setEncoding(2).setSampleRate(SAMPLE_RATE).setChannelMask(12).build();
        int min = AudioRecord.getMinBufferSize(SAMPLE_RATE, 12, 2);
        this.record = new AudioRecord.Builder().setAudioFormat(fmt).setBufferSizeInBytes(Math.max(min * 4, 131072)).setAudioPlaybackCaptureConfig(cfg).build();
        File dir = new File(Synth.PATH_RECORDINGS);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("No se pudo crear " + dir);
        }
        final File out = new File(dir, "Grabacion_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".wav");
        final Mp3Encoder enc = new Mp3Encoder(out.getAbsolutePath(), SAMPLE_RATE, 256);
        this.stopFlag = false;
        running = true;
        lastError = null;
        this.record.startRecording();
        this.worker = new Thread(new Runnable() { // from class: net.duceng.xmidi.util.RecorderService.2
            @Override // java.lang.Runnable
            public void run() {
                Process.setThreadPriority(-19);
                byte[] buf = new byte[32768];
                String err = null;
                while (!RecorderService.this.stopFlag) {
                    try {
                        int n = RecorderService.this.record.read(buf, 0, buf.length);
                        if (n > 0) {
                            enc.encode(buf, n);
                        } else if (n < 0) {
                            err = "Error de captura (" + n + ")";
                            break;
                        }
                    } catch (Throwable t) {
                        err = "Error al grabar: " + t.getMessage();
                    }
                }
                try {
                    enc.finish();
                } catch (Throwable th) {
                }
                RecorderService.this.finish(out.getAbsolutePath(), err);
            }
        }, "mp3-rec");
        this.worker.start();
    }

    private void stopRecording() {
        this.stopFlag = true;
        if (this.worker == null) {
            finish(null, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void finish(final String path, final String err) {
        running = false;
        lastFile = path;
        lastError = err;
        try {
            if (this.record != null) {
                this.record.stop();
                this.record.release();
            }
        } catch (Throwable th) {
        }
        this.record = null;
        try {
            if (this.projection != null) {
                this.projection.stop();
            }
        } catch (Throwable th2) {
        }
        this.projection = null;
        final Listener l = listener;
        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: net.duceng.xmidi.util.RecorderService.3
            @Override // java.lang.Runnable
            public void run() {
                if (l != null) {
                    l.onFinished(path, err);
                }
            }
        });
        stopForeground(true);
        stopSelf();
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.stopFlag = true;
        super.onDestroy();
    }
}
