package app;

public final class GameConfig {
    public static final String TITLE = "Ultimate Top-Down Racing";

    public static final int DESIGN_WIDTH = 1280;
    public static final int DESIGN_HEIGHT = 800;

    public static final int HUD_HEIGHT = 80;
    public static final int CONTROLS_HEIGHT = 64;

    public static final int WORLD_WIDTH = DESIGN_WIDTH;

    public static final int WORLD_HEIGHT = 720;

    public static final int VIEW_HEIGHT = DESIGN_HEIGHT - HUD_HEIGHT - CONTROLS_HEIGHT;

    public static final double VIEW_SCALE = (double) VIEW_HEIGHT / WORLD_HEIGHT;

    public static final int MIN_WIDTH = 960;
    public static final int MIN_HEIGHT = 600;

    public static final int[] LAP_OPTIONS = {1, 3, 5};
    public static final int NAME_MAX_LENGTH = 12;

    public static final double PHYSICS_STEP = 1.0 / 120.0;
    public static final double COUNTDOWN_SECONDS = 3.0;

    public static final double SPEED_SCALE = 0.55;
    public static final double KMH_PER_UNIT = 0.4;

    public static final double ROAD_HALF_WIDTH = 52;
    public static final double SHOULDER_WIDTH = 44;

    private GameConfig() {}
}
