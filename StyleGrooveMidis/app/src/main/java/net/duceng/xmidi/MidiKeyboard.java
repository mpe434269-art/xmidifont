package net.duceng.xmidi;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.midi.MidiDevice;
import android.media.midi.MidiDeviceInfo;
import android.media.midi.MidiManager;
import android.media.midi.MidiOutputPort;
import android.media.midi.MidiReceiver;
import android.os.Handler;
import java.util.ArrayList;
import net.duceng.midi.MidiInParser;

/**
 * Entrada de un teclado MIDI real (USB OTG o Bluetooth LE MIDI ya conectado al sistema) con
 * android.media.midi. Todo es defensivo: si no hay soporte MIDI o falla algo, simplemente no hay
 * dispositivo y nunca se lanza una excepcion hacia la pantalla.
 * Los eventos llegan en el hilo MIDI y se reenvian al hilo principal (handler) sin bloquear.
 */
public final class MidiKeyboard {
    public interface Listener extends MidiInParser.Listener {
        /** Cambia el numero de teclados conectados (connected = hay al menos uno). */
        void connectionChanged(boolean connected, String name);
    }

    private static final class Open {
        int id;
        MidiDevice device;
        MidiOutputPort port;
        String name;
    }

    private final Context ctx;
    private final Handler main;
    private final Listener out;
    private final ArrayList<Open> opened = new ArrayList<>();
    private final ArrayList<Integer> opening = new ArrayList<>();
    private MidiManager mm;
    private MidiManager.DeviceCallback cb;
    private boolean started = false;

    public MidiKeyboard(Context ctx, Handler main, Listener out) {
        this.ctx = ctx;
        this.main = main;
        this.out = out;
    }

    public boolean isSupported() {
        try {
            return this.ctx.getPackageManager().hasSystemFeature(PackageManager.FEATURE_MIDI);
        } catch (Throwable t) {
            return false;
        }
    }

    public boolean isConnected() {
        return !this.opened.isEmpty();
    }

    public void start() {
        if (this.started) {
            return;
        }
        try {
            if (!isSupported()) {
                return;
            }
            this.mm = (MidiManager) this.ctx.getSystemService(Context.MIDI_SERVICE);
            if (this.mm == null) {
                return;
            }
            this.cb = new MidiManager.DeviceCallback() {
                @Override
                public void onDeviceAdded(MidiDeviceInfo info) {
                    openDevice(info);
                }

                @Override
                public void onDeviceRemoved(MidiDeviceInfo info) {
                    closeDevice(info.getId());
                }
            };
            this.mm.registerDeviceCallback(this.cb, this.main);
            this.started = true;
            MidiDeviceInfo[] list = this.mm.getDevices();
            if (list != null) {
                for (MidiDeviceInfo i : list) {
                    openDevice(i);
                }
            }
        } catch (Throwable t) {
            // sin MIDI: la pantalla seguira mostrando "Piano not connected"
        }
    }

    public void stop() {
        try {
            if (this.mm != null && this.cb != null) {
                this.mm.unregisterDeviceCallback(this.cb);
            }
        } catch (Throwable ignored) {
        }
        this.cb = null;
        this.started = false;
        boolean had = !this.opened.isEmpty();
        for (Open o : new ArrayList<>(this.opened)) {
            closeQuiet(o);
        }
        this.opened.clear();
        this.opening.clear();
        if (had) {
            this.out.connectionChanged(false, null);
        }
    }

    /** Abre un dispositivo Bluetooth LE MIDI (lo elige el usuario en el dialogo). */
    public void openBluetooth(BluetoothDevice dev) {
        try {
            if (this.mm == null) {
                this.mm = (MidiManager) this.ctx.getSystemService(Context.MIDI_SERVICE);
            }
            if (this.mm == null || dev == null) {
                return;
            }
            this.mm.openBluetoothDevice(dev, new MidiManager.OnDeviceOpenedListener() {
                @Override
                public void onDeviceOpened(MidiDevice device) {
                    attach(device);
                }
            }, this.main);
        } catch (Throwable ignored) {
        }
    }

    private void openDevice(MidiDeviceInfo info) {
        try {
            if (info == null || info.getOutputPortCount() < 1) {
                return; // no manda datos (p. ej. solo recibe)
            }
            final Integer id = Integer.valueOf(info.getId());
            if (this.opening.contains(id) || find(info.getId()) != null) {
                return;
            }
            this.opening.add(id);
            this.mm.openDevice(info, new MidiManager.OnDeviceOpenedListener() {
                @Override
                public void onDeviceOpened(MidiDevice device) {
                    MidiKeyboard.this.opening.remove(id);
                    attach(device);
                }
            }, this.main);
        } catch (Throwable ignored) {
        }
    }

    private void attach(MidiDevice device) {
        if (device == null) {
            return;
        }
        try {
            final MidiDeviceInfo info = device.getInfo();
            if (find(info.getId()) != null || info.getOutputPortCount() < 1) {
                device.close();
                return;
            }
            MidiOutputPort port = device.openOutputPort(0);
            if (port == null) {
                device.close();
                return;
            }
            final MidiInParser parser = new MidiInParser(new Poster());
            port.connect(new MidiReceiver() {
                @Override
                public void onSend(byte[] msg, int offset, int count, long timestamp) {
                    try {
                        parser.feed(msg, offset, count);
                    } catch (Throwable ignored) {
                    }
                }
            });
            Open o = new Open();
            o.id = info.getId();
            o.device = device;
            o.port = port;
            String nm = null;
            try {
                nm = info.getProperties().getString(MidiDeviceInfo.PROPERTY_NAME);
            } catch (Throwable ignored) {
            }
            o.name = nm;
            boolean first = this.opened.isEmpty();
            this.opened.add(o);
            if (first) {
                this.out.connectionChanged(true, nm);
            }
        } catch (Throwable t) {
            try {
                device.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private Open find(int id) {
        for (Open o : this.opened) {
            if (o.id == id) {
                return o;
            }
        }
        return null;
    }

    private void closeDevice(int id) {
        this.opening.remove(Integer.valueOf(id));
        Open o = find(id);
        if (o == null) {
            return;
        }
        this.opened.remove(o);
        closeQuiet(o);
        if (this.opened.isEmpty()) {
            this.out.connectionChanged(false, null);
        }
    }

    private static void closeQuiet(Open o) {
        try {
            if (o.port != null) {
                o.port.close();
            }
        } catch (Throwable ignored) {
        }
        try {
            if (o.device != null) {
                o.device.close();
            }
        } catch (Throwable ignored) {
        }
    }

    /** Reenvia cada evento del hilo MIDI al hilo principal, en orden. */
    private final class Poster implements MidiInParser.Listener {
        @Override
        public void noteOn(final int ch, final int note, final int vel) {
            MidiKeyboard.this.main.post(new Runnable() {
                @Override
                public void run() {
                    MidiKeyboard.this.out.noteOn(ch, note, vel);
                }
            });
        }

        @Override
        public void noteOff(final int ch, final int note) {
            MidiKeyboard.this.main.post(new Runnable() {
                @Override
                public void run() {
                    MidiKeyboard.this.out.noteOff(ch, note);
                }
            });
        }

        @Override
        public void controller(final int ch, final int cc, final int val) {
            MidiKeyboard.this.main.post(new Runnable() {
                @Override
                public void run() {
                    MidiKeyboard.this.out.controller(ch, cc, val);
                }
            });
        }

        @Override
        public void pitchBend(final int ch, final int value14) {
            MidiKeyboard.this.main.post(new Runnable() {
                @Override
                public void run() {
                    MidiKeyboard.this.out.pitchBend(ch, value14);
                }
            });
        }

        @Override
        public void program(final int ch, final int prog) {
            // se ignora: los cambios de programa del teclado no tocan las voces de la app
        }
    }
}
