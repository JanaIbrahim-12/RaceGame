package players;

import javafx.scene.input.KeyCode;

public enum PlayerInput {
    P1(
            KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D,
            KeyCode.R, KeyCode.SPACE, KeyCode.SHIFT,
            "W", "S", "A", "D", "R", "SPACE", "SHIFT"
    ),

    P2(
            KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT,
            KeyCode.ENTER, KeyCode.PERIOD, KeyCode.SLASH,
            "↑", "↓", "←", "→", "ENTER", ".", "/"
    );

    private final KeyCode accelerate, brake, left, right, respawn, handbrake, nitro;

    private final String accelerateLabel, brakeLabel, leftLabel, rightLabel;
    private final String respawnLabel, handbrakeLabel, nitroLabel;

    PlayerInput(
            KeyCode accelerate, KeyCode brake, KeyCode left, KeyCode right,
            KeyCode respawn, KeyCode handbrake, KeyCode nitro,
            String accelerateLabel, String brakeLabel,
            String leftLabel, String rightLabel,
            String respawnLabel, String handbrakeLabel, String nitroLabel
    ) {
        this.accelerate = accelerate;
        this.brake = brake;
        this.left = left;
        this.right = right;
        this.respawn = respawn;
        this.handbrake = handbrake;
        this.nitro = nitro;

        this.accelerateLabel = accelerateLabel;
        this.brakeLabel = brakeLabel;
        this.leftLabel = leftLabel;
        this.rightLabel = rightLabel;
        this.respawnLabel = respawnLabel;
        this.handbrakeLabel = handbrakeLabel;
        this.nitroLabel = nitroLabel;
    }

    public KeyCode accelerate() { return accelerate; }
    public KeyCode brake() { return brake; }
    public KeyCode left() { return left; }
    public KeyCode right() { return right; }
    public KeyCode respawn() { return respawn; }
    public KeyCode handbrake() { return handbrake; }
    public KeyCode nitro() { return nitro; }

    public String accelerateLabel() { return accelerateLabel; }
    public String brakeLabel() { return brakeLabel; }
    public String leftLabel() { return leftLabel; }
    public String rightLabel() { return rightLabel; }
    public String respawnLabel() { return respawnLabel; }
    public String handbrakeLabel() { return handbrakeLabel; }
    public String nitroLabel() { return nitroLabel; }
}
