package fx;

import javafx.scene.Node;
import javafx.scene.transform.Translate;

public class ScreenShake {
    private final Translate offset = new Translate();
    private double remaining;
    private double duration = 1;
    private double intensity;
    private boolean enabled = true;

    public ScreenShake(Node target) { target.getTransforms().add(offset); }

    public void setEnabled(boolean enabled) { this.enabled = enabled; if (!enabled) stop(); }

    public void shake(double strength, double seconds) {
        if (!enabled) return;
        if (strength >= intensity * (remaining / duration)) {
            intensity = strength;
            duration = Math.max(0.05, seconds);
            remaining = duration;
        }
    }

    public void update(double dt) {
        if (remaining <= 0) return;
        remaining -= dt;
        if (remaining <= 0) { stop(); return; }
        double mag = intensity * (remaining / duration);
        offset.setX((Math.random() - 0.5) * 2 * mag);
        offset.setY((Math.random() - 0.5) * 2 * mag);
    }

    private void stop() { remaining = 0; intensity = 0; offset.setX(0); offset.setY(0); }
}
