package players;

import javafx.scene.input.KeyCode;
import java.util.EnumSet;
import java.util.Set;

public class InputManager {
    private final Set<KeyCode> pressed = EnumSet.noneOf(KeyCode.class);
    private final Set<KeyCode> tapped = EnumSet.noneOf(KeyCode.class);

    public void press(KeyCode code) {
        if (code != null && pressed.add(code)) tapped.add(code);
    }

    public void release(KeyCode code) { if (code != null) pressed.remove(code); }

    public void clear() { pressed.clear(); tapped.clear(); }

    public void clearTaps() { tapped.clear(); }

    public boolean isDown(KeyCode code) { return pressed.contains(code); }

    public boolean consumeTap(KeyCode code) { return tapped.remove(code); }

    public boolean accelerating(PlayerInput p) { return pressed.contains(p.accelerate()); }
    public boolean braking(PlayerInput p) { return pressed.contains(p.brake()); }
    public boolean left(PlayerInput p) { return pressed.contains(p.left()); }
    public boolean right(PlayerInput p) { return pressed.contains(p.right()); }
    public boolean handbraking(PlayerInput p) { return pressed.contains(p.handbrake()); }
    public boolean nitro(PlayerInput p) { return pressed.contains(p.nitro()); }
}
