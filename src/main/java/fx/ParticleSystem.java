package fx;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Random;

public final class ParticleSystem {
    private static final int MAX = 700;

    private final Canvas canvas;
    private final Random rng = new Random();
    private final double[] x = new double[MAX], y = new double[MAX], vx = new double[MAX], vy = new double[MAX];
    private final double[] life = new double[MAX], maxLife = new double[MAX], size = new double[MAX];
    private final double[] grow = new double[MAX], drag = new double[MAX], gravity = new double[MAX];
    private final Color[] color = new Color[MAX];
    private int count;
    private boolean enabled = true;

    public ParticleSystem(Canvas canvas) { this.canvas = canvas; }

    public void setEnabled(boolean enabled) { this.enabled = enabled; if (!enabled) count = 0; }

    public void emit(double px, double py, double pvx, double pvy, double radius, double seconds,
                     Color c, double growPerSecond, double dragPerSecond, double gravityPerSecond) {
        if (!enabled || count >= MAX) return;
        int i = count++;
        x[i] = px; y[i] = py; vx[i] = pvx; vy[i] = pvy; size[i] = radius;
        life[i] = seconds; maxLife[i] = seconds; color[i] = c;
        grow[i] = growPerSecond; drag[i] = dragPerSecond; gravity[i] = gravityPerSecond;
    }

    public void burst(double px, double py, Color c, int n, double speed, double seconds) {
        for (int i = 0; i < n; i++) {
            double a = rng.nextDouble() * Math.PI * 2, s = speed * (0.3 + rng.nextDouble() * 0.7);
            emit(px, py, Math.cos(a) * s, Math.sin(a) * s, 2 + rng.nextDouble() * 2.5,
                    seconds * (0.6 + rng.nextDouble() * 0.6), c, -2, 2.5, 0);
        }
    }

    public void spray(double px, double py, double angle, double spread, double speed, int n, double radius,
                      double seconds, Color c, double growPerSecond) {
        for (int i = 0; i < n; i++) {
            double a = angle + (rng.nextDouble() - 0.5) * spread, s = speed * (0.5 + rng.nextDouble() * 0.5);
            emit(px, py, Math.cos(a) * s, Math.sin(a) * s, radius * (0.7 + rng.nextDouble() * 0.6),
                    seconds * (0.7 + rng.nextDouble() * 0.5), c, growPerSecond, 3, 0);
        }
    }

    public void confetti(double width, int n) {
        Color[] palette = {Color.web("#ffc21a"), Color.web("#38a8ff"), Color.web("#ff4d6d"), Color.web("#f5f6f8"), Color.web("#6ee7a0")};
        for (int i = 0; i < n; i++)
            emit(rng.nextDouble() * width, -20 - rng.nextDouble() * 200, (rng.nextDouble() - 0.5) * 80,
                    80 + rng.nextDouble() * 120, 3 + rng.nextDouble() * 3, 5 + rng.nextDouble() * 3,
                    palette[rng.nextInt(palette.length)], 0, 0.2, 40);
    }

    public void clear() { count = 0; }

    public void update(double dt) {
        for (int i = count - 1; i >= 0; i--) {
            life[i] -= dt;
            if (life[i] <= 0) { swapRemove(i); continue; }
            double d = Math.exp(-drag[i] * dt);
            vx[i] *= d; vy[i] = vy[i] * d + gravity[i] * dt;
            x[i] += vx[i] * dt; y[i] += vy[i] * dt;
            size[i] = Math.max(0.3, size[i] + grow[i] * dt);
        }
    }

    private void swapRemove(int i) {
        int last = --count;
        if (i == last) return;
        x[i] = x[last]; y[i] = y[last]; vx[i] = vx[last]; vy[i] = vy[last]; life[i] = life[last];
        maxLife[i] = maxLife[last]; size[i] = size[last]; grow[i] = grow[last]; drag[i] = drag[last];
        gravity[i] = gravity[last]; color[i] = color[last];
    }

    public void render() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (int i = 0; i < count; i++) {
            gc.setGlobalAlpha(Math.max(0, Math.min(1, life[i] / maxLife[i])) * 0.9);
            gc.setFill(color[i]);
            gc.fillOval(x[i] - size[i], y[i] - size[i], size[i] * 2, size[i] * 2);
        }
        gc.setGlobalAlpha(1);
    }
}
