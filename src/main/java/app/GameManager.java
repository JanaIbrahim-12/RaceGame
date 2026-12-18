package app;

import audio.AudioManager;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import tracks.Track;
import tracks.TrackFactory;
import tracks.TrackTheme;
import ui.HowToPlayScreen;
import ui.MainMenu;
import ui.RaceScreen;
import ui.RaceSetupScreen;
import ui.SettingsScreen;
import vehicles.VehicleType;

public class GameManager {
    private static final GameManager INSTANCE = new GameManager();
    public static GameManager get() { return INSTANCE; }

    private Stage stage;
    private SceneManager scenes;
    private GameState state = GameState.MENU;

    private String p1Name = "Player 1";
    private String p2Name = "Player 2";
    private VehicleType p1Vehicle = VehicleType.SPORTS_CAR;
    private VehicleType p2Vehicle = VehicleType.TRUCK;
    private int lapCount = 3;
    private TrackTheme trackTheme = TrackTheme.GREEN_VALLEY;

    private GameManager() {}

    public void initialize(Stage stage) {
        this.stage = stage;
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        double scale = Math.min(1.0, Math.min(area.getWidth() * 0.94 / GameConfig.DESIGN_WIDTH,
                (area.getHeight() - 40) * 0.94 / GameConfig.DESIGN_HEIGHT));
        this.scenes = new SceneManager(stage, GameConfig.DESIGN_WIDTH * scale, GameConfig.DESIGN_HEIGHT * scale);
        stage.setTitle(GameConfig.TITLE);
        stage.setMinWidth(GameConfig.MIN_WIDTH);
        stage.setMinHeight(GameConfig.MIN_HEIGHT);
        AudioManager.get().initialize();
        showMainMenu();
        stage.show();
    }

    public void showMainMenu() { state = GameState.MENU; scenes.show(new MainMenu(this)); }
    public void showRaceSetup() { state = GameState.RACE_SETUP; scenes.show(new RaceSetupScreen(this)); }
    public void showSettings() { state = GameState.SETTINGS; scenes.show(new SettingsScreen(this)); }
    public void showHowToPlay() { state = GameState.HOW_TO_PLAY; scenes.show(new HowToPlayScreen(this)); }

    public void startRace() {
        Track track = TrackFactory.create(trackTheme);
        state = GameState.RACE;
        scenes.show(new RaceScreen(this, scenes, track, p1Name, p1Vehicle, p2Name, p2Vehicle, lapCount));
    }

    public void exitGame() { if (stage != null) stage.close(); }

    public SceneManager getScenes() { return scenes; }
    public GameState getState() { return state; }
    public void setState(GameState s) { state = s; }

    public String getP1Name() { return p1Name; }
    public String getP2Name() { return p2Name; }
    public VehicleType getP1Vehicle() { return p1Vehicle; }
    public VehicleType getP2Vehicle() { return p2Vehicle; }
    public int getLapCount() { return lapCount; }
    public TrackTheme getTrackTheme() { return trackTheme; }

    public void setP1Name(String n) { p1Name = cleanName(n, "Player 1"); }
    public void setP2Name(String n) { p2Name = cleanName(n, "Player 2"); }
    public void setP1Vehicle(VehicleType t) { if (t != null) p1Vehicle = t; }
    public void setP2Vehicle(VehicleType t) { if (t != null) p2Vehicle = t; }
    public void setLapCount(int laps) {
        for (int allowed : GameConfig.LAP_OPTIONS) if (allowed == laps) { lapCount = laps; return; }
    }
    public void setTrackTheme(TrackTheme t) { if (t != null) trackTheme = t; }

    private static String cleanName(String n, String fallback) {
        if (n == null || n.isBlank()) return fallback;
        String t = n.trim();
        return t.length() > GameConfig.NAME_MAX_LENGTH ? t.substring(0, GameConfig.NAME_MAX_LENGTH) : t;
    }
}
