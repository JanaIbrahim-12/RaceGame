package race;

public class RaceTimer {
    private double elapsed = 0;
    private boolean running = false;

    public void start() { running = true; }
    public void stop() { running = false; }
    public void tick(double dt) { if (running) elapsed += dt; }
    public double getElapsed() { return elapsed; }
    public boolean isRunning() { return running; }
    public void reset() { elapsed = 0; running = false; }

    public String format() { return format(elapsed); }

    public static String format(double seconds) {
        if (seconds < 0) return "--:--.--";
        int hundredths = (int) Math.floor(seconds * 100 + 1e-9);
        int m = hundredths / 6000, s = (hundredths / 100) % 60, cs = hundredths % 100;
        return String.format("%02d:%02d.%02d", m, s, cs);
    }
}
