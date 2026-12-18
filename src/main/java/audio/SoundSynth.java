package audio;

import java.util.Random;

final class SoundSynth {
    static final float RATE = 22050f;
    private static final Random RNG = new Random(11);

    private SoundSynth() {}

    static byte[] build(String name) {
        float[] s = switch (name) {
            case "click" -> tone(1500, 900, 0.045, 0.35, 2);
            case "countdown" -> add(tone(660, 660, 0.16, 0.5, 1.5), tone(1320, 1320, 0.16, 0.12, 1.5), 0);
            case "go" -> add(tone(990, 990, 0.45, 0.5, 1.2), tone(1980, 1980, 0.45, 0.15, 1.2), 0);
            case "checkpoint" -> seq(tone(880, 880, 0.07, 0.4, 1.5), tone(1320, 1320, 0.12, 0.4, 1.5));
            case "lap" -> seq(tone(660, 660, 0.09, 0.45, 1.2), tone(880, 880, 0.09, 0.45, 1.2),
                    tone(1100, 1100, 0.09, 0.45, 1.2), tone(1320, 1320, 0.3, 0.45, 1.5));
            case "boost" -> add(tone(250, 1100, 0.55, 0.35, 0.6), noise(0.55, 0.22, 0.25, 0.8), 0);
            case "oil" -> add(tone(380, 110, 0.4, 0.4, 1.2), noise(0.4, 0.3, 0.08, 1.2), 0);
            case "crash" -> add(noise(0.32, 0.8, 0.5, 2.2), tone(120, 45, 0.32, 0.7, 2), 0);
            case "wall" -> add(noise(0.2, 0.6, 0.12, 2.5), tone(85, 40, 0.2, 0.6, 2), 0);
            case "bump" -> add(noise(0.14, 0.5, 0.3, 2.5), tone(150, 70, 0.14, 0.5, 2), 0);
            case "respawn" -> tone(200, 900, 0.28, 0.4, 1.0);
            case "victory", "win" -> seq(tone(523, 523, 0.13, 0.45, 1.0), tone(659, 659, 0.13, 0.45, 1.0),
                    tone(784, 784, 0.13, 0.45, 1.0), add(tone(1047, 1047, 0.55, 0.45, 1.4), tone(523, 523, 0.55, 0.25, 1.4), 0));
            default -> null;
        };
        return s == null ? null : toPcm(s);
    }

    private static float[] tone(double f0, double f1, double dur, double vol, double decay) {
        int n = (int) (dur * RATE);
        float[] out = new float[n];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double f = f0 + (f1 - f0) * t;
            phase += 2 * Math.PI * f / RATE;
            double env = Math.min(1, i / (RATE * 0.004)) * Math.pow(1 - t, decay);
            out[i] = (float) ((Math.sin(phase) + 0.25 * Math.sin(2 * phase)) * env * vol * 0.8);
        }
        return out;
    }

    private static float[] noise(double dur, double vol, double coef, double decay) {
        int n = (int) (dur * RATE);
        float[] out = new float[n];
        double y = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            y += coef * (RNG.nextDouble() * 2 - 1 - y);
            out[i] = (float) (y * Math.pow(1 - t, decay) * vol * 1.6);
        }
        return out;
    }

    private static float[] add(float[] a, float[] b, int offset) {
        float[] out = new float[Math.max(a.length, b.length + offset)];
        System.arraycopy(a, 0, out, 0, a.length);
        for (int i = 0; i < b.length; i++) out[i + offset] += b[i];
        return out;
    }

    private static float[] seq(float[]... parts) {
        int total = 0;
        for (float[] p : parts) total += p.length;
        float[] out = new float[total];
        int pos = 0;
        for (float[] p : parts) { System.arraycopy(p, 0, out, pos, p.length); pos += p.length; }
        return out;
    }

    private static byte[] toPcm(float[] s) {
        byte[] out = new byte[s.length * 2];
        for (int i = 0; i < s.length; i++) {
            int v = (int) (Math.max(-1f, Math.min(1f, s[i])) * 30000);
            out[i * 2] = (byte) (v & 0xff);
            out[i * 2 + 1] = (byte) ((v >> 8) & 0xff);
        }
        return out;
    }
}
