package ui;

import app.GameConfig;
import app.GameManager;
import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;
import tracks.Track;
import tracks.TrackFactory;
import tracks.TrackTheme;
import vehicles.Vehicle;
import vehicles.VehicleFactory;
import vehicles.VehicleType;

public final class RaceSetupScreen implements Screen {
    private static final VehicleType[] TYPES = VehicleType.values();
    private static final double MAX_SPEED, MAX_ACCEL, MAX_HANDLING;

    static {
        double s = 0, a = 0, h = 0;
        for (VehicleType t : TYPES) {
            Vehicle v = VehicleFactory.create(t);
            s = Math.max(s, v.getMaxSpeed()); a = Math.max(a, v.getAcceleration()); h = Math.max(h, v.getHandling());
        }
        MAX_SPEED = s; MAX_ACCEL = a; MAX_HANDLING = h;
    }

    private final GameManager gm;
    private final Pane root = Ui.screenBase();
    private final PlayerPanel[] panels = new PlayerPanel[2];
    private final TrackTheme[] themes = TrackTheme.byDifficulty();
    private final Track[] tracks = new Track[themes.length];
    private final StackPane thumbBox = new StackPane();
    private final Text trackName = Ui.text("", Ui.display(30), Ui.TEXT);
    private final Text trackFacts = Ui.text("", Ui.mono(14), Ui.MUTED);
    private final Group difficulty = new Group();
    private int trackIndex;
    private AnimationTimer spin;

    public RaceSetupScreen(GameManager gm) {
        this.gm = gm;
        for (int i = 0; i < tracks.length; i++) tracks[i] = TrackFactory.create(themes[i]);
        for (int i = 0; i < themes.length; i++) if (themes[i] == gm.getTrackTheme()) trackIndex = i;

        put(Ui.text("Race setup", Ui.display(46), Ui.TEXT), 60, 78);
        put(Ui.text("Pick a vehicle each, the number of laps and the circuit.", Ui.text(15, false), Ui.MUTED), 62, 104);

        panels[0] = new PlayerPanel(0, gm.getP1Vehicle(), gm.getP1Name(), 50, 124);
        panels[1] = new PlayerPanel(1, gm.getP2Vehicle(), gm.getP2Name(), 650, 124);
        root.getChildren().addAll(panels[0].root, panels[1].root);

        buildBottom();
        refreshTrack();
    }

    private void put(Text t, double x, double y) { t.setX(x); t.setY(y); root.getChildren().add(t); }

    private void buildBottom() {
        double y = 520;
        put(Ui.text("Laps", Ui.text(16, true), Ui.MUTED), 50, y + 20);
        Segment[] segs = new Segment[GameConfig.LAP_OPTIONS.length];
        for (int i = 0; i < segs.length; i++) {
            int laps = GameConfig.LAP_OPTIONS[i];
            segs[i] = new Segment(String.valueOf(laps), laps == gm.getLapCount());
            segs[i].setLayoutX(50 + i * 88);
            segs[i].setLayoutY(y + 34);
            segs[i].setOnMouseClicked(e -> {
                gm.setLapCount(laps);
                for (Segment s : segs) s.setSelected(s == e.getSource());
            });
            root.getChildren().add(segs[i]);
        }

        put(Ui.text("Circuit", Ui.text(16, true), Ui.MUTED), 340, y + 20);
        thumbBox.setLayoutX(340); thumbBox.setLayoutY(y + 34);
        thumbBox.setPrefSize(300, 169);
        Rectangle frame = new Rectangle(300, 169);
        frame.setFill(Color.TRANSPARENT); frame.setStroke(Ui.LINE); frame.setStrokeWidth(2);
        Group thumbArea = new Group(thumbBox, frame);
        frame.setLayoutX(340); frame.setLayoutY(y + 34);
        root.getChildren().addAll(thumbArea);

        trackName.setX(666); trackName.setY(y + 62);
        trackFacts.setX(666); trackFacts.setY(y + 94);
        difficulty.setLayoutX(666); difficulty.setLayoutY(y + 118);
        root.getChildren().addAll(trackName, trackFacts, difficulty);

        SkewButton prev = new SkewButton("<", false, 52, 44, false, () -> stepTrack(-1));
        SkewButton next = new SkewButton(">", false, 52, 44, false, () -> stepTrack(1));
        prev.setLayoutX(666); prev.setLayoutY(y + 140);
        next.setLayoutX(730); next.setLayoutY(y + 140);

        root.getChildren().addAll(prev, next);

        SkewButton start = new SkewButton("Start race", true, 300, 84, gm::startRace);
        start.setLayoutX(930); start.setLayoutY(y + 34);
        SkewButton back = new SkewButton("Back", false, 220, 52, gm::showMainMenu);
        back.setLayoutX(930); back.setLayoutY(y + 136);
        root.getChildren().addAll(start, back);
    }

    private void stepTrack(int d) {
        trackIndex = (trackIndex + d + tracks.length) % tracks.length;
        refreshTrack();
    }

    private void refreshTrack() {
        Track t = tracks[trackIndex];
        TrackTheme theme = t.getTheme();
        gm.setTrackTheme(theme);
        thumbBox.getChildren().setAll(TrackRenderer.thumbnail(t, 300));
        trackName.setText(theme.display);
        trackFacts.setText(t.getCheckpoints().size() + " checkpoints  \u00b7  " + t.getObjects().size() + " objects");
        difficulty.getChildren().clear();
        for (int i = 0; i < 3; i++) {
            Circle dot = new Circle(6 + i * 20, 0, 6, i < theme.difficulty ? Ui.ACCENT : Ui.LINE);
            difficulty.getChildren().add(dot);
        }
        Text label = Ui.text(theme.difficulty == 1 ? "Easy" : theme.difficulty == 2 ? "Medium" : "Hard", Ui.text(13, true), Ui.MUTED);
        label.setX(70); label.setY(5);
        difficulty.getChildren().add(label);
    }

    @Override public Pane root() { return root; }

    @Override public void onShow() {
        spin = new AnimationTimer() {
            private long last;
            @Override public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min(0.05, (now - last) / 1e9);
                last = now;
                for (PlayerPanel p : panels) p.spin(dt);
            }
        };
        spin.start();
    }

    @Override public void onHide() { if (spin != null) spin.stop(); }

    private static final class Segment extends StackPane {
        private final Polygon shape = Ui.slant(76, 54, 12);
        private final Text label;

        Segment(String text, boolean selected) {
            label = Ui.text(text, Ui.display(26), Ui.TEXT);
            getChildren().addAll(shape, label);
            setPrefSize(76, 54); setMinSize(76, 54); setMaxSize(76, 54);
            setCursor(javafx.scene.Cursor.HAND);
            setSelected(selected);
        }

        void setSelected(boolean on) {
            shape.setFill(on ? Ui.ACCENT : Ui.PANEL_2);
            shape.setStroke(on ? Ui.ACCENT.darker() : Ui.LINE);
            label.setFill(on ? Color.web("#16120a") : Ui.TEXT);
        }
    }

    private final class PlayerPanel {
        private final int index;
        private final Color color;
        private final Pane root = new Pane();
        private final Group preview = new Group();
        private final Text vehicleName = Ui.text("", Ui.display(32), Ui.TEXT);
        private final Text counter = Ui.text("", Ui.mono(14), Ui.MUTED);
        private final StatBar speedBar, accelBar, handlingBar;
        private int typeIndex;
        private VehicleSprite sprite;
        private double angle;

        PlayerPanel(int index, VehicleType initial, String name, double x, double y) {
            this.index = index;
            this.color = Ui.playerColor(index);
            root.setLayoutX(x); root.setLayoutY(y);
            for (int i = 0; i < TYPES.length; i++) if (TYPES[i] == initial) typeIndex = i;

            Rectangle bg = new Rectangle(580, 376, Ui.PANEL);
            Rectangle edge = new Rectangle(6, 376, color);
            root.getChildren().addAll(bg, edge);

            Polygon tab = new Polygon(0, 0, 74, 0, 60, 42, 0, 42);
            tab.setFill(color);
            tab.setLayoutX(6); tab.setLayoutY(18);
            Text number = Ui.text("P" + (index + 1), Ui.display(28), Color.web("#0c0e12"));
            number.setX(22); number.setY(50);

            TextField field = new TextField(name);
            field.setPromptText("Player " + (index + 1));
            field.setLayoutX(100); field.setLayoutY(18);
            field.setPrefSize(250, 42);
            field.setStyle("-fx-background-color: #12151a; -fx-text-fill: #f2f4f7; -fx-font-size: 20px; -fx-font-weight: bold;"
                    + "-fx-border-color: " + Ui.hex(color) + "; -fx-border-width: 0 0 3 0; -fx-prompt-text-fill: #5b6573;"
                    + "-fx-highlight-fill: #ffc21a; -fx-highlight-text-fill: #12151a; -fx-padding: 4 10 4 10;");
            field.setTextFormatter(new TextFormatter<String>(c -> c.getControlNewText().length() <= GameConfig.NAME_MAX_LENGTH ? c : null));
            field.textProperty().addListener((o, a, b) -> { if (index == 0) gm.setP1Name(b); else gm.setP2Name(b); });
            if (index == 0) gm.setP1Name(name); else gm.setP2Name(name);

            Ellipse floor = new Ellipse(125, 214, 100, 52);
            floor.setFill(Color.web("#12151a"));
            floor.setStroke(color);
            floor.setStrokeWidth(2);
            preview.setLayoutX(125); preview.setLayoutY(204);

            vehicleName.setX(262); vehicleName.setY(112);
            counter.setX(262); counter.setY(136);
            SkewButton prev = new SkewButton("<", false, 52, 44, false, () -> step(-1));
            SkewButton next = new SkewButton(">", false, 52, 44, false, () -> step(1));
            prev.setLayoutX(262); prev.setLayoutY(150);
            next.setLayoutX(326); next.setLayoutY(150);

            speedBar = new StatBar("Top speed", 262, 222);
            accelBar = new StatBar("Acceleration", 262, 252);
            handlingBar = new StatBar("Handling", 262, 282);

            root.getChildren().addAll(tab, number, field, floor, preview, vehicleName, counter, prev, next,
                    speedBar.group, accelBar.group, handlingBar.group);
            show(false);
        }

        private void step(int d) { typeIndex = (typeIndex + d + TYPES.length) % TYPES.length; show(true); }

        private void show(boolean animate) {
            VehicleType type = TYPES[typeIndex];
            if (index == 0) gm.setP1Vehicle(type); else gm.setP2Vehicle(type);
            Vehicle v = VehicleFactory.create(type);
            if (sprite != null) preview.getChildren().remove(sprite);
            sprite = new VehicleSprite(v, null);
            double k = Math.min(2.4, 150.0 / v.getLength());
            sprite.setScaleX(k); sprite.setScaleY(k);
            preview.getChildren().add(sprite);

            vehicleName.setText(v.getName());
            counter.setText((typeIndex + 1) + " / " + TYPES.length);
            speedBar.set(v.getMaxSpeed() / MAX_SPEED, String.valueOf((int) Math.round(v.getMaxSpeed() * GameConfig.KMH_PER_UNIT)) + " km/h", animate);
            accelBar.set(v.getAcceleration() / MAX_ACCEL, String.valueOf((int) v.getAcceleration()), animate);
            handlingBar.set(v.getHandling() / MAX_HANDLING, String.format("%.1f", v.getHandling()), animate);
        }

        void spin(double dt) {
            angle += dt * 0.9;
            if (sprite != null) sprite.setPose(0, 0, angle, Math.sin(angle * 2) * 0.4);
        }
    }

    private static final class StatBar {
        private static final double W = 130;
        private final Group group = new Group();
        private final Rectangle fill = new Rectangle(0, 0, 0, 10);
        private final Text value;

        StatBar(String label, double x, double y) {
            Text l = Ui.text(label, Ui.text(14, true), Ui.MUTED);
            l.setX(0); l.setY(0);
            Rectangle back = new Rectangle(100, -10, W, 10);
            back.setFill(Ui.LINE);
            fill.setX(100); fill.setY(-10); fill.setFill(Ui.ACCENT);
            value = Ui.text("", Ui.mono(13), Ui.TEXT);
            value.setX(100 + W + 10); value.setY(0);
            group.getChildren().addAll(l, back, fill, value);
            group.setLayoutX(x); group.setLayoutY(y);
        }

        void set(double ratio, String text, boolean animate) {
            value.setText(text);
            double target = W * Math.max(0.04, Math.min(1, ratio));
            if (!animate) { fill.setWidth(target); return; }
            new Timeline(new KeyFrame(Duration.millis(220), new KeyValue(fill.widthProperty(), target))).play();
        }
    }
}
