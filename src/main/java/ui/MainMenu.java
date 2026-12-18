package ui;

import app.GameConfig;
import app.GameManager;
import audio.AudioManager;
import javafx.animation.AnimationTimer;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import tracks.Track;
import tracks.TrackFactory;
import tracks.TrackGeometry;
import tracks.TrackTheme;
import vehicles.Vehicle;
import vehicles.VehicleFactory;
import vehicles.VehicleType;
import java.util.Random;

public final class MainMenu implements Screen {
    private final GameManager gm;
    private final Pane root = new Pane();
    private final Track track;
    private final Demo[] demos;
    private AnimationTimer timer;

    private static final class Demo {
        final Vehicle vehicle;
        final VehicleSprite sprite;
        double s, speed, lateral;
        Demo(VehicleType type, double s, double speed, double lateral) {
            vehicle = VehicleFactory.create(type);
            sprite = new VehicleSprite(vehicle, null);
            this.s = s; this.speed = speed; this.lateral = lateral;
        }
    }

    public MainMenu(GameManager gm) {
        this.gm = gm;
        root.setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setMinSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setMaxSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setStyle("-fx-background-color: #0c0e12;");

        TrackTheme[] themes = TrackTheme.values();
        track = TrackFactory.create(themes[new Random().nextInt(themes.length)]);
        Group scene = new Group(TrackRenderer.createCanvas(track));
        VehicleType[] types = {VehicleType.SPORTS_CAR, VehicleType.RALLY_CAR, VehicleType.MUSCLE_CAR, VehicleType.FORMULA_CAR};
        demos = new Demo[types.length];
        double len = track.getLength();
        for (int i = 0; i < types.length; i++) {
            demos[i] = new Demo(types[i], len * i / types.length, 170 + i * 8, (i % 2 == 0 ? -18 : 18));
            scene.getChildren().add(demos[i].sprite);
        }
        scene.setLayoutY((GameConfig.DESIGN_HEIGHT - GameConfig.WORLD_HEIGHT) / 2.0);

        Rectangle shade = new Rectangle(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        shade.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0c0e12", 0.97)), new Stop(0.45, Color.web("#0c0e12", 0.86)),
                new Stop(1, Color.web("#0c0e12", 0.30))));

        Polygon stripe = new Polygon(0, 0, 18, 0, 18 + 90, 800, 90, 800);
        stripe.setFill(Ui.ACCENT);
        stripe.setLayoutX(0);

        Text a = Ui.text("Ultimate", Ui.display(44), Ui.TEXT);
        a.setX(150); a.setY(205);
        Text b = Ui.text("Top-down", Ui.display(112), Ui.TEXT);
        b.setX(146); b.setY(305);
        Text c = Ui.text("racing", Ui.display(112), Ui.ACCENT);
        c.setX(146); c.setY(405);

        VBox buttons = new VBox(14,
                new SkewButton("Play", true, 380, 66, gm::showRaceSetup),
                new SkewButton("How to play", false, 380, 54, gm::showHowToPlay),
                new SkewButton("Settings", false, 380, 54, gm::showSettings),
                new SkewButton("Exit", false, 380, 54, gm::exitGame));
        buttons.setLayoutX(150);
        buttons.setLayoutY(450);

        Text hint = Ui.text("F11 toggles full screen", Ui.text(14, false), Ui.MUTED);
        hint.setX(150); hint.setY(765);

        root.getChildren().addAll(scene, shade, stripe, a, b, c, buttons, hint);
    }

    @Override public Pane root() { return root; }

    @Override public void onShow() {
        AudioManager.get().playMusic("menu");
        timer = new AnimationTimer() {
            private long last;
            @Override public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min(0.05, (now - last) / 1e9);
                last = now;
                TrackGeometry g = track.getGeometry();
                for (Demo d : demos) {
                    d.s += d.speed * dt;
                    var p = g.pointAt(d.s);
                    double x = p.x() - Math.sin(p.angle()) * d.lateral, y = p.y() + Math.cos(p.angle()) * d.lateral;
                    d.sprite.setPose(x, y, p.angle(), 0);
                }
            }
        };
        timer.start();
    }

    @Override public void onHide() {
        if (timer != null) timer.stop();
        AudioManager.get().stopMusic();
    }
}
