package ui;

import app.GameConfig;
import app.GameManager;
import app.GameState;
import app.SceneManager;
import app.Settings;
import audio.AudioManager;
import fx.ParticleSystem;
import fx.ScreenShake;
import fx.SkidMarks;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.beans.value.ChangeListener;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.scene.text.Text;
import javafx.util.Duration;
import objects.TrackObject;
import physics.Hitbox;
import players.Player;
import race.RaceController;
import race.RaceListener;
import race.RaceResult;
import race.RaceTimer;
import tracks.Checkpoint;
import tracks.Gate;
import tracks.Surface;
import tracks.Track;
import tracks.TrackGeometry;
import vehicles.Vehicle;
import vehicles.VehicleType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class RaceScreen implements Screen, RaceListener {
    private static final double W = GameConfig.WORLD_WIDTH;
    private static final double H = GameConfig.WORLD_HEIGHT;

    private final GameManager gm;
    private final SceneManager scenes;
    private final Track track;
    private final int laps;
    private final RaceController race;
    private final AudioManager audio = AudioManager.get();
    private final Random rng = new Random();

    private final Pane root = new Pane();
    private final Group world = new Group();
    private final Canvas skidCanvas = new Canvas(W, H);
    private final Canvas particleCanvas = new Canvas(W, H);
    private final ParticleSystem particles = new ParticleSystem(particleCanvas);
    private final SkidMarks skids = new SkidMarks(skidCanvas);
    private final ScreenShake shake = new ScreenShake(world);
    private final HudView hud;
    private final VehicleSprite[] sprites = new VehicleSprite[2];
    private final Group[] tags = new Group[2];
    private final List<TrackObjectView> objectViews = new ArrayList<>();
    private final Group debugLayer = new Group();
    private final Circle[] debugCircles = new Circle[2 * Hitbox.CIRCLES];
    private final double[] circleBuf = new double[Hitbox.CIRCLES * 3];

    private final Text countdownText = Ui.text("", Ui.display(200), Color.WHITE);
    private final StackPane bannerBox = new StackPane();
    private final Text bannerText = Ui.text("", Ui.display(34), Color.web("#0c0e12"));
    private final Polygon bannerShape = new Polygon();
    private final Pane hints = new HBox(30);
    private final PausePanel pausePanel;
    private ResultsPanel resultsPanel;
    private SequentialTransition bannerAnim;

    private double time;
    private final double[] damageAcc = new double[2];
    private final boolean[] wasNitro = new boolean[2];
    private final double[] smokeAcc = new double[2], flameAcc = new double[2], dustAcc = new double[2];
    private final double[] wallSfxAt = new double[2];
    private boolean resultsShown;
    private boolean debug;

    private final EventHandler<KeyEvent> pressHandler = this::onKeyPressed;
    private final EventHandler<KeyEvent> releaseHandler = this::onKeyReleased;
    private final ChangeListener<Boolean> focusListener = (o, was, focused) -> { if (!focused) pauseRace(); };

    public RaceScreen(GameManager gm, SceneManager scenes, Track track, String name1, VehicleType type1,
                      String name2, VehicleType type2, int laps) {
        this.gm = gm;
        this.scenes = scenes;
        this.track = track;
        this.laps = laps;
        this.race = new RaceController(track, name1, type1, name2, type2, laps, this);
        this.hud = new HudView(track, race.getPlayers(), laps);

        root.setPrefSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setMinSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setMaxSize(GameConfig.DESIGN_WIDTH, GameConfig.DESIGN_HEIGHT);
        root.setStyle("-fx-background-color: #0c0e12;");

        Group objects = new Group();
        for (TrackObject o : track.getObjects()) {
            TrackObjectView v = new TrackObjectView(o);
            objectViews.add(v);
            objects.getChildren().add(v.getNode());
        }
        Group cars = new Group();
        for (int i = 0; i < 2; i++) {
            Player p = race.getPlayers().get(i);
            sprites[i] = new VehicleSprite(p.getVehicle(), Ui.playerColor(i));
            sprites[i].setHeadlights(track.getTheme().isNight());
            sprites[i].sync(p.getVehicle(), false, 0);
            cars.getChildren().add(sprites[i]);
            tags[i] = buildTag(i);
        }
        world.getChildren().addAll(TrackRenderer.createCanvas(track), objects, skidCanvas, cars,
                tags[0], tags[1], particleCanvas, debugLayer);
        Group scaled = new Group(world);
        scaled.getTransforms().add(new Scale(GameConfig.VIEW_SCALE, GameConfig.VIEW_SCALE, 0, 0));
        scaled.setTranslateX((W - W * GameConfig.VIEW_SCALE) / 2);
        Pane worldPane = new Pane(scaled);
        worldPane.setPrefSize(W, GameConfig.VIEW_HEIGHT);
        worldPane.setStyle("-fx-background-color: " + track.getTheme().grassColor + ";");
        worldPane.setClip(new Rectangle(W, GameConfig.VIEW_HEIGHT));
        worldPane.relocate(0, GameConfig.HUD_HEIGHT);
        shake.setEnabled(Settings.isScreenShake());
        particles.setEnabled(Settings.isParticles());

        countdownText.setStroke(Color.web("#12151a"));
        countdownText.setStrokeWidth(8);
        countdownText.setEffect(new DropShadow(30, Ui.ACCENT));
        countdownText.setOpacity(0);
        bannerShape.setFill(Ui.ACCENT);
        bannerBox.getChildren().addAll(bannerShape, bannerText);
        bannerBox.setOpacity(0);
        bannerBox.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        hints.getChildren().addAll(
                ControlCard.create(race.getPlayers().get(0).getInput(), race.getPlayers().get(0).getName(), Ui.P1),
                ControlCard.create(race.getPlayers().get(1).getInput(), race.getPlayers().get(1).getName(), Ui.P2));
        ((HBox) hints).setAlignment(Pos.CENTER);
        hints.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        hints.setVisible(Settings.isControlsHint());

        StackPane overlay = new StackPane(hints, countdownText, bannerBox);
        StackPane.setAlignment(bannerBox, Pos.TOP_CENTER);
        StackPane.setMargin(bannerBox, new javafx.geometry.Insets(36, 0, 0, 0));
        overlay.setPrefSize(W, GameConfig.VIEW_HEIGHT);
        overlay.setMouseTransparent(true);
        overlay.relocate(0, GameConfig.HUD_HEIGHT);

        pausePanel = new PausePanel(this::resumeRace, this::restart, this::menu);
        Pane controlsBar = ControlsBar.create();
        controlsBar.relocate(0, GameConfig.HUD_HEIGHT + GameConfig.VIEW_HEIGHT);
        root.getChildren().addAll(worldPane, hud.getRoot(), overlay, pausePanel, controlsBar);
        hud.update(race);
    }

    @Override public Pane root() { return root; }

    @Override public void onShow() {
        var scene = scenes.scene();
        scene.addEventFilter(KeyEvent.KEY_PRESSED, pressHandler);
        scene.addEventFilter(KeyEvent.KEY_RELEASED, releaseHandler);
        scenes.stage().focusedProperty().addListener(focusListener);
        audio.stopMusic();
        audio.playMusic("race");
        audio.startEngine();
        audio.setEnginePaused(false);
        race.start();
    }

    @Override public void onHide() {
        var scene = scenes.scene();
        scene.removeEventFilter(KeyEvent.KEY_PRESSED, pressHandler);
        scene.removeEventFilter(KeyEvent.KEY_RELEASED, releaseHandler);
        scenes.stage().focusedProperty().removeListener(focusListener);
        race.stop();
        audio.stopEngine();
        audio.stopMusic();
    }

    private void onKeyPressed(KeyEvent e) {
        KeyCode k = e.getCode();
        if (k == KeyCode.F11) return;
        if (resultsShown) {
            if (k == KeyCode.ENTER || k == KeyCode.SPACE) restart();
            else if (k == KeyCode.ESCAPE || k == KeyCode.M) menu();
            e.consume();
            return;
        }
        if (race.isPaused()) {
            if (k == KeyCode.ESCAPE || k == KeyCode.P || k == KeyCode.ENTER || k == KeyCode.SPACE) resumeRace();
            else if (k == KeyCode.R) restart();
            else if (k == KeyCode.M || k == KeyCode.Q) menu();
            e.consume();
            return;
        }
        if (k == KeyCode.ESCAPE || k == KeyCode.P) { pauseRace(); e.consume(); return; }
        if (k == KeyCode.F1) { toggleDebug(); e.consume(); return; }
        race.getInput().press(k);
        e.consume();
    }

    private void onKeyReleased(KeyEvent e) { race.getInput().release(e.getCode()); }

    private void pauseRace() {
        if (resultsShown || race.isPaused() || race.getPhase() == RaceController.Phase.FINISHED) return;
        race.pause();
        pausePanel.setVisible(true);
        audio.setEnginePaused(true);
    }

    private void resumeRace() {
        race.resume();
        pausePanel.setVisible(false);
        audio.setEnginePaused(false);
    }

    private void restart() { gm.startRace(); }
    private void menu() { gm.showMainMenu(); }

    @Override public void onFrame(double dt) {
        time += dt;
        List<Player> players = race.getPlayers();
        for (Player p : players) {
            Vehicle v = p.getVehicle();
            int i = p.getIndex();
            sprites[i].sync(v, p.isBraking(), time);
            tags[i].setTranslateX(v.getX());
            tags[i].setTranslateY(v.getY() - v.getLength() * 0.5 - 22);
            emitEffects(p, dt);
            if (p.isNitroActive() && !wasNitro[i]) audio.playSfx("boost");
            wasNitro[i] = p.isNitroActive();
            audio.setEngine(i, Math.abs(v.getSpeed()) / (v.getMaxSpeed() * GameConfig.SPEED_SCALE), p.isThrottle() ? 1 : 0);
        }
        for (TrackObjectView v : objectViews) v.update(time, dt);
        particles.update(dt);
        particles.render();
        shake.update(dt);
        hud.update(race);
        if (debug) updateDebug();
    }

    private static final Color SMOKE = Color.web("#e6e6e6");
    private static final Color FLAME = Color.web("#7dd3fc");

    private void emitEffects(Player p, double dt) {
        int i = p.getIndex();
        Vehicle v = p.getVehicle();
        double h = v.getHeading(), speed = v.getSpeed(), top = v.getMaxSpeed() * GameConfig.SPEED_SCALE;
        double len = v.getLength(), halfTrack = v.getWidth() * 0.42;
        double cos = Math.cos(h), sin = Math.sin(h);
        double rx = v.getX() - cos * len * 0.34, ry = v.getY() - sin * len * 0.34;
        double nx = -sin, ny = cos;

        boolean skidding = (v.getDriftFactor() > 0.3 && Math.abs(speed) > 50) || (p.isBraking() && speed > top * 0.45);
        if (skidding) {
            double amount = Math.max(v.getDriftFactor(), 0.5);
            skids.mark(i, v.getX(), v.getY(), h, halfTrack, len * 0.34, 0.22 * amount);
            smokeAcc[i] += 45 * amount * dt;
            while (smokeAcc[i] >= 1) {
                smokeAcc[i] -= 1;
                double side = rng.nextBoolean() ? 1 : -1;
                particles.emit(rx + nx * side * halfTrack, ry + ny * side * halfTrack,
                        -cos * 25 + (rng.nextDouble() - 0.5) * 30, -sin * 25 + (rng.nextDouble() - 0.5) * 30,
                        4, 0.7, SMOKE, 16, 2, 0);
            }
        } else {
            skids.lift(i);
        }
        if (v.getBoostTimer() > 0 || p.isNitroActive()) {
            flameAcc[i] += 90 * dt;
            while (flameAcc[i] >= 1) {
                flameAcc[i] -= 1;
                particles.spray(rx, ry, h + Math.PI, 0.5, 260, 1, 3, 0.35, FLAME, -4);
            }
        }
        if (v.getDamage() > 35) {
            boolean bad = v.getDamage() > 70;
            damageAcc[i] += (bad ? 28 : 12) * dt;
            while (damageAcc[i] >= 1) {
                damageAcc[i] -= 1;
                double hx = v.getX() + cos * len * 0.30 + (rng.nextDouble() - 0.5) * 8;
                double hy = v.getY() + sin * len * 0.30 + (rng.nextDouble() - 0.5) * 8;
                particles.emit(hx, hy, -cos * 20 + (rng.nextDouble() - 0.5) * 20, -sin * 20 - 18 + (rng.nextDouble() - 0.5) * 20,
                        3, 0.9, bad ? Color.web("#2b2d30") : Color.web("#8a8d92"), 12, 1.5, 0);
                if (bad && rng.nextDouble() < 0.15) particles.burst(hx, hy, Color.web("#ffb347"), 2, 90, 0.25);
            }
        }
        if (p.getSurface() != Surface.ROAD && Math.abs(speed) > 40) {
            dustAcc[i] += 50 * dt;
            while (dustAcc[i] >= 1) {
                dustAcc[i] -= 1;
                particles.emit(rx + (rng.nextDouble() - 0.5) * 20, ry + (rng.nextDouble() - 0.5) * 20,
                        -cos * 40 + (rng.nextDouble() - 0.5) * 60, -sin * 40 + (rng.nextDouble() - 0.5) * 60,
                        3.5, 0.6, dustColor(), 10, 2, 0);
            }
        }
    }

    private Color dustColor() {
        return switch (track.getTheme()) {
            case GREEN_VALLEY -> Color.web("#7a5a35");
            case DESERT_SPEEDWAY -> Color.web("#e0c48a");
            case NEON_CITY -> Color.web("#6d5bd0");
            case SNOW_MOUNTAIN -> Color.WHITE;
            case INDUSTRIAL_CIRCUIT -> Color.web("#9a9da2");
            case MAGMA_RUN -> Color.web("#6b5754");
            case CORAL_BAY -> Color.web("#f1dca7");
            case REDWOOD_PASS -> Color.web("#8a6a44");
        };
    }

    @Override public void onCountdown(String text) {
        audio.playSfx("GO!".equals(text) ? "go" : "countdown");
        countdownText.setText(text);
        countdownText.setFill("GO!".equals(text) ? Ui.ACCENT : Color.WHITE);
        ScaleTransition scale = new ScaleTransition(Duration.millis(380), countdownText);
        scale.setFromX(1.6); scale.setFromY(1.6); scale.setToX(1); scale.setToY(1);
        FadeTransition fade = new FadeTransition(Duration.millis("GO!".equals(text) ? 800 : 900), countdownText);
        fade.setFromValue(1); fade.setToValue(0); fade.setDelay(Duration.millis(120));
        new ParallelTransition(scale, fade).play();
    }

    @Override public void onRaceStart() {
        hints.setVisible(false);
    }

    @Override public void onCheckpoint(Player p, int index) { audio.playSfx("checkpoint"); }

    @Override public void onLapCompleted(Player p, double lapTime, boolean best) {
        if (p.hasFinished()) return;
        audio.playSfx("lap");
        Color c = Ui.playerColor(p.getIndex());
        if (p.getCompletedLaps() == p.getRequiredLaps() - 1)
            banner(p.getName() + "  \u00b7  final lap", c, 1.8);
        else
            banner(p.getName() + "  \u00b7  lap " + p.getCompletedLaps() + "  " + RaceTimer.format(lapTime) + (best ? "  best" : ""), c, 1.6);
    }

    @Override public void onObjectHit(Player p, TrackObject o) {
        audio.playSfx(o.getSoundName());
        int index = track.getObjects().indexOf(o);
        if (index >= 0) objectViews.get(index).knock();
        switch (o.getKind()) {
            case OBSTACLE -> { particles.burst(o.getX(), o.getY(), Color.web("#ffb347"), 14, 260, 0.5); shake.shake(5, 0.25); }
            case BOOST -> particles.burst(o.getX(), o.getY(), Ui.BOOST, 18, 300, 0.5);
            case OIL -> particles.burst(o.getX(), o.getY(), Color.web("#3a2650"), 16, 140, 0.7);
        }
    }

    @Override public void onWallHit(Player p, double impact) {
        Vehicle v = p.getVehicle();
        if (time - wallSfxAt[p.getIndex()] > 0.35) { audio.playSfx("wall"); wallSfxAt[p.getIndex()] = time; }
        particles.burst(v.getX(), v.getY(), Color.web("#ffd27a"), 8, 220, 0.4);
        shake.shake(Math.min(8, impact / 35), 0.25);
    }

    @Override public void onVehicleCollision(Player a, Player b, double strength) {
        audio.playSfx("bump");
        Vehicle va = a.getVehicle(), vb = b.getVehicle();
        particles.burst((va.getX() + vb.getX()) / 2, (va.getY() + vb.getY()) / 2, Color.web("#ffe08a"), 10, 240, 0.4);
        shake.shake(Math.min(7, strength / 50), 0.22);
    }

    @Override public void onRespawn(Player p) {
        audio.playSfx("respawn");
        Vehicle v = p.getVehicle();
        particles.burst(v.getX(), v.getY(), Ui.playerColor(p.getIndex()), 18, 200, 0.6);
        skids.lift(p.getIndex());
    }

    @Override public void onRaceFinish(RaceResult result) {
        gm.setState(GameState.RESULTS);
        audio.playSfx("victory");
        particles.confetti(W, 170);
        if (result.isDraw()) banner("Draw", Ui.ACCENT, 3.0);
        else banner(result.getWinner().getName() + " wins", Ui.playerColor(result.getWinner().getIndex()), 3.0);
        PauseTransition wait = new PauseTransition(Duration.millis(1500));
        wait.setOnFinished(e -> {
            resultsPanel = new ResultsPanel(result, laps, this::restart, this::menu);
            resultsPanel.setOpacity(0);
            root.getChildren().add(resultsPanel);
            resultsShown = true;
            FadeTransition in = new FadeTransition(Duration.millis(300), resultsPanel);
            in.setToValue(1);
            in.play();
        });
        wait.play();
    }

    private void banner(String text, Color color, double seconds) {
        if (bannerAnim != null) bannerAnim.stop();
        bannerText.setText(text);
        double w = bannerText.getLayoutBounds().getWidth() + 90, h = 62;
        bannerShape.getPoints().setAll(18.0, 0.0, w, 0.0, w - 18, h, 0.0, h);
        bannerShape.setFill(color);
        bannerBox.setPrefSize(w, h);
        bannerBox.setMinSize(w, h);
        FadeTransition in = new FadeTransition(Duration.millis(160), bannerBox);
        in.setToValue(1);
        PauseTransition hold = new PauseTransition(Duration.seconds(seconds));
        FadeTransition out = new FadeTransition(Duration.millis(350), bannerBox);
        out.setToValue(0);
        bannerAnim = new SequentialTransition(in, hold, out);
        bannerAnim.play();
    }

    private Group buildTag(int index) {
        Color c = Ui.playerColor(index);
        Rectangle box = new Rectangle(-17, -10, 34, 20);
        box.setArcWidth(6); box.setArcHeight(6);
        box.setFill(c);
        Polygon tip = new Polygon(-5, 10, 5, 10, 0, 17);
        tip.setFill(c);
        Text t = Ui.text("P" + (index + 1), Ui.text(13, true), Color.web("#0c0e12"));
        t.setX(-t.getLayoutBounds().getWidth() / 2);
        t.setY(5);
        Group g = new Group(box, tip, t);
        g.setMouseTransparent(true);
        return g;
    }

    private void toggleDebug() {
        debug = !debug;
        if (debugLayer.getChildren().isEmpty() && debug) buildDebug();
        debugLayer.setVisible(debug);
    }

    private void buildDebug() {
        for (Checkpoint cp : track.getCheckpoints()) debugLayer.getChildren().add(gateShape(cp.getGate(), Color.web("#22d3ee")));
        debugLayer.getChildren().add(gateShape(track.getFinishLine(), Color.WHITE));
        TrackGeometry g = track.getGeometry();
        Polygon centre = new Polygon();
        for (int i = 0; i < g.sampleCount(); i += 3) centre.getPoints().addAll(g.sampleX(i), g.sampleY(i));
        centre.setFill(null);
        centre.setStroke(Color.web("#ffffff", 0.35));
        centre.getStrokeDashArray().addAll(8.0, 8.0);
        debugLayer.getChildren().add(centre);
        for (int i = 0; i < debugCircles.length; i++) {
            debugCircles[i] = new Circle(1, Color.TRANSPARENT);
            debugCircles[i].setStroke(i < Hitbox.CIRCLES ? Ui.P1 : Ui.P2);
            debugLayer.getChildren().add(debugCircles[i]);
        }
        debugLayer.setMouseTransparent(true);
    }

    private Rectangle gateShape(Gate g, Color c) {
        Rectangle r = new Rectangle(g.getX() - g.getDepth() / 2, g.getY() - g.getWidth() / 2, g.getDepth(), g.getWidth());
        r.setFill(Color.color(c.getRed(), c.getGreen(), c.getBlue(), 0.18));
        r.setStroke(c);
        r.setStrokeWidth(2);
        r.setRotate(Math.toDegrees(g.getAngle()));
        return r;
    }

    private void updateDebug() {
        for (int p = 0; p < 2; p++) {
            Hitbox.fill(race.getPlayers().get(p).getVehicle(), circleBuf);
            for (int c = 0; c < Hitbox.CIRCLES; c++) {
                Circle circle = debugCircles[p * Hitbox.CIRCLES + c];
                circle.setCenterX(circleBuf[c * 3]); circle.setCenterY(circleBuf[c * 3 + 1]); circle.setRadius(circleBuf[c * 3 + 2]);
            }
        }
    }
}
