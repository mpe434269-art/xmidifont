package net.duceng.xmidi.util;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.media.AudioAttributes;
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

/**
 * Graba SOLO el audio que produce esta app (AudioPlaybackCapture, sin microfono ni audio de otras apps)
 * y lo guarda como MP3 estereo 44.1 kHz / 256 kbps en la carpeta recordings.
 */
public class RecorderService extends Service {
    public static final String ACTION_START = "net.duceng.xsynth.REC_START";
    public static final String ACTION_STOP = "net.duceng.xsynth.REC_STOP";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_DATA = "data";
    private static final String CHANNEL = "rec";
    private static final int SAMPLE_RATE = 44100;
    private static final int KBPS = 256;

    public static volatile boolean running = false;
    public static volatile String lastFile = null;
    public static volatile String lastError = null;

    public interface Listener {
        void onFinished(String path, String error);
    }

    public static volatile Listener listener = null;

    private MediaProjection projection;
    private AudioRecord record;
    private Thread worker;
    private volatile boolean stopFlag = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (ACTION_STOP.equals(intent.getAction())) {
            stopRecording();
            return START_NOT_STICKY;
        }
        if (running) {
            return START_NOT_STICKY;
        }
        startForegroundCompat();
        try {
            begin(intent.getIntExtra(EXTRA_CODE, 0), (Intent) intent.getParcelableExtra(EXTRA_DATA));
        } catch (Throwable t) {
            finish(null, "No se pudo iniciar la grabacion: " + t.getMessage());
        }
        return START_NOT_STICKY;
    }

    private void startForegroundCompat() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(new NotificationChannel(CHANNEL, "Grabacion", NotificationManager.IMPORTANCE_LOW));
        }
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CHANNEL) : new Notification.Builder(this);
        b.setContentTitle("Grabando audio de la app").setContentText("Toca el boton de grabar para terminar").setSmallIcon(R.drawable.ic_launcher).setOngoing(true);
        Notification n = b.build();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(4711, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
        } else {
            startForeground(4711, n);
        }
    }

    private void begin(int code, Intent data) throws Exception {
        if (Build.VERSION.SDK_INT < 29) {
            throw new IllegalStateException("Requiere Android 10 o superior");
        }
        MediaProjectionManager mgr = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        projection = mgr.getMediaProjection(code, data);
        if (projection == null) {
            throw new IllegalStateException("Permiso de captura denegado");
        }
        projection.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                stopFlag = true;
            }
        }, new Handler(Looper.getMainLooper()));
        AudioPlaybackCaptureConfiguration cfg = new AudioPlaybackCaptureConfiguration.Builder(projection)
                .addMatchingUsage(AudioAttributes.USAGE_MEDIA)
                .addMatchingUsage(AudioAttributes.USAGE_GAME)
                .addMatchingUsage(AudioAttributes.USAGE_UNKNOWN)
                .addMatchingUid(Process.myUid())
                .build();
        AudioFormat fmt = new AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(SAMPLE_RATE)
                .setChannelMask(AudioFormat.CHANNEL_IN_STEREO)
                .build();
        int min = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_STEREO, AudioFormat.ENCODING_PCM_16BIT);
        record = new AudioRecord.Builder()
                .setAudioFormat(fmt)
                .setBufferSizeInBytes(Math.max(min * 4, 1 << 17))
                .setAudioPlaybackCaptureConfig(cfg)
                .build();
        File dir = new File(Synth.PATH_RECORDINGS);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IllegalStateException("No se pudo crear " + dir);
        }
        final File out = new File(dir, "Grabacion_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date()) + ".mp3");
        final Mp3Encoder enc = new Mp3Encoder(out.getAbsolutePath(), SAMPLE_RATE, KBPS);
        stopFlag = false;
        running = true;
        lastError = null;
        record.startRecording();
        worker = new Thread(new Runnable() {
            @Override
            public void run() {
                Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO);
                byte[] buf = new byte[1 << 15];
                String err = null;
                try {
                    while (!stopFlag) {
                        int n = record.read(buf, 0, buf.length);
                        if (n > 0) {
                            enc.encode(buf, n);
                        } else if (n < 0) {
                            err = "Error de captura (" + n + ")";
                            break;
                        }
                    }
                } catch (Throwable t) {
                    err = "Error al grabar: " + t.getMessage();
                }
                try {
                    enc.finish();
                } catch (Throwable ignored) {
                }
                finish(out.getAbsolutePath(), err);
            }
        }, "mp3-rec");
        worker.start();
    }

    private void stopRecording() {
        stopFlag = true;
        if (worker == null) {
            finish(null, null);
        }
    }

    private void finish(String path, String err) {
        running = false;
        lastFile = path;
        lastError = err;
        try {
            if (record != null) {
                record.stop();
                record.release();
            }
        } catch (Throwable ignored) {
        }
        record = null;
        try {
            if (projection != null) {
                projection.stop();
            }
        } catch (Throwable ignored) {
        }
        projection = null;
        final Listener l = listener;
        final String p = path;
        final String e = err;
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                if (l != null) {
                    l.onFinished(p, e);
                }
            }
        });
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        stopFlag = true;
        super.onDestroy();
    }
}
