package audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

final class EngineSynth implements Runnable {
    private static final int RATE = 22050;
    private static final int FRAMES = 441;

    private final double[] speed = new double[2];
    private final double[] throttle = new double[2];
    private volatile boolean running;
    private volatile boolean silent;
    private volatile double volume = 0.5;
    private Thread thread;

    void setVoice(int voice, double speedRatio, double throttleAmount) {
        speed[voice] = speedRatio;
        throttle[voice] = throttleAmount;
    }

    void setVolume(double v) { volume = v; }
    void setSilent(boolean s) { silent = s; }

    void start() {
        if (running) return;
        running = true;
        thread = new Thread(this, "engine-synth");
        thread.setDaemon(true);
        thread.start();
    }

    void stop() { running = false; }

    @Override public void run() {
        SourceDataLine line;
        try {
            line = AudioSystem.getSourceDataLine(new AudioFormat(RATE, 16, 2, true, false));
            line.open(new AudioFormat(RATE, 16, 2, true, false), FRAMES * 4 * 3);
            line.start();
        } catch (Exception | LinkageError e) {
            running = false;
            return;
        }
        double[] phase = new double[2], freq = {45, 45}, amp = new double[2];
        byte[] buf = new byte[FRAMES * 4];
        while (running) {
            for (int i = 0; i < FRAMES; i++) {
                double left = 0, right = 0;
                for (int v = 0; v < 2; v++) {
                    double targetF = 42 + 150 * Math.min(1.4, Math.max(0, speed[v]));
                    freq[v] += (targetF - freq[v]) * 0.0015;
                    double targetA = silent ? 0 : 0.05 + 0.13 * throttle[v] + 0.06 * Math.min(1, speed[v]);
                    amp[v] += (targetA - amp[v]) * 0.002;
                    phase[v] += 2 * Math.PI * freq[v] / RATE;
                    double w = Math.sin(phase[v]) + 0.55 * Math.sin(2 * phase[v]) + 0.3 * Math.sin(3 * phase[v] + 1)
                            + 0.15 * Math.sin(5 * phase[v]);
                    double s = w * amp[v] * volume;
                    left += s * (v == 0 ? 0.8 : 0.35);
                    right += s * (v == 0 ? 0.35 : 0.8);
                }
                short l = (short) (Math.max(-1, Math.min(1, left)) * 20000);
                short r = (short) (Math.max(-1, Math.min(1, right)) * 20000);
                buf[i * 4] = (byte) l; buf[i * 4 + 1] = (byte) (l >> 8);
                buf[i * 4 + 2] = (byte) r; buf[i * 4 + 3] = (byte) (r >> 8);
            }
            line.write(buf, 0, buf.length);
        }
        line.stop();
        line.close();
    }
}
