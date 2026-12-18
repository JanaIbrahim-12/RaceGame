package ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import objects.Obstacle;
import objects.TrackObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class TrackObjectView {
    private final Group node = new Group();
    private final Group art = new Group();
    private final List<Polygon> chevrons = new ArrayList<>();
    private Ellipse sheen;
    private double knock;

    public TrackObjectView(TrackObject obj) {
        node.setTranslateX(obj.getX());
        node.setTranslateY(obj.getY());
        Ellipse shadow = new Ellipse(3, 4, obj.getRadius(), obj.getRadius() * 0.85);
        shadow.setFill(Color.web("#000000", 0.28));
        node.getChildren().addAll(shadow, art);
        switch (obj.getKind()) {
            case OBSTACLE -> buildObstacle(((Obstacle) obj).getStyle(), obj);
            case BOOST -> buildBoost(obj);
            case OIL -> buildOil();
        }
    }

    public Node getNode() { return node; }

    public void knock() { knock = 0.5; }

    public void update(double time, double dt) {
        for (int i = 0; i < chevrons.size(); i++)
            chevrons.get(i).setOpacity(0.3 + 0.7 * Math.max(0, Math.sin(time * 7 - i * 1.3)));
        if (sheen != null) { sheen.setRotate(time * 25); sheen.setOpacity(0.35 + 0.2 * Math.sin(time * 2)); }
        if (knock > 0) {
            knock = Math.max(0, knock - dt);
            double f = knock / 0.5;
            art.setRotate(Math.sin(knock * 45) * 16 * f);
            art.setScaleX(1 + 0.22 * f); art.setScaleY(1 + 0.22 * f);
        } else if (art.getRotate() != 0 && chevrons.isEmpty()) {
            art.setRotate(0); art.setScaleX(1); art.setScaleY(1);
        }
    }

    private void buildObstacle(Obstacle.Style style, TrackObject o) {
        switch (style) {
            case CONE -> {
                Circle outer = new Circle(15, Color.web("#ff7a1a")); outer.setStroke(Color.web("#b9480a")); outer.setStrokeWidth(2);
                art.getChildren().addAll(outer, new Circle(10, Color.WHITE), new Circle(5.5, Color.web("#ff7a1a")));
            }
            case BARREL -> {
                Circle b = new Circle(17);
                b.setFill(new RadialGradient(0, 0, -4, -4, 24, false, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#ef6a5c")), new Stop(1, Color.web("#8f2a22"))));
                b.setStroke(Color.web("#4f1712")); b.setStrokeWidth(2);
                Circle ring = new Circle(11); ring.setFill(null); ring.setStroke(Color.web("#ffffff", 0.35)); ring.setStrokeWidth(2);
                Circle lid = new Circle(4, Color.web("#4f1712"));
                art.getChildren().addAll(b, ring, lid);
            }
            case TIRES -> {
                double[][] pos = {{-8, -6}, {8, -4}, {0, 8}};
                for (double[] p : pos) {
                    Circle t = new Circle(p[0], p[1], 11, Color.web("#15171a")); t.setStroke(Color.web("#3a3e44")); t.setStrokeWidth(3);
                    art.getChildren().addAll(t, new Circle(p[0], p[1], 4.5, Color.web("#3a3e44")));
                }
            }
            case ROCK -> {
                Random rng = new Random((long) (o.getX() * 31 + o.getY()));
                double r = o.getRadius();
                Polygon rock = new Polygon(), light = new Polygon();
                for (int i = 0; i < 9; i++) {
                    double a = i * Math.PI * 2 / 9, k = 0.8 + rng.nextDouble() * 0.35;
                    rock.getPoints().addAll(Math.cos(a) * r * k, Math.sin(a) * r * k);
                    light.getPoints().addAll(Math.cos(a) * r * k * 0.55 - 3, Math.sin(a) * r * k * 0.55 - 4);
                }
                rock.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.web("#9a9da2")), new Stop(1, Color.web("#575a5f"))));
                rock.setStroke(Color.web("#3d4045")); rock.setStrokeWidth(2);
                light.setFill(Color.web("#ffffff", 0.18));
                art.getChildren().addAll(rock, light);
            }
        }
    }

    private void buildBoost(TrackObject o) {
        Rectangle pad = new Rectangle(-30, -20, 60, 40);
        pad.setArcWidth(12); pad.setArcHeight(12);
        pad.setFill(Color.web("#ffc21a", 0.18)); pad.setStroke(Ui.ACCENT); pad.setStrokeWidth(2);
        art.getChildren().add(pad);
        for (int i = 0; i < 3; i++) {
            Polygon ch = new Polygon(-7, -12, 3, 0, -7, 12, -1, 12, 9, 0, -1, -12);
            ch.setFill(Ui.ACCENT);
            ch.setTranslateX(-17 + i * 16);
            chevrons.add(ch);
            art.getChildren().add(ch);
        }
        art.setRotate(Math.toDegrees(o.getAngle()));
        art.setEffect(new DropShadow(12, Ui.ACCENT));
        node.getChildren().remove(0);
    }

    private void buildOil() {
        RadialGradient oil = new RadialGradient(0, 0, 0, 0, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1a1226")), new Stop(1, Color.web("#05050a")));
        double[][] blobs = {{0, 0, 30, 21}, {14, -7, 16, 11}, {-16, 8, 14, 10}, {-6, -14, 12, 8}, {20, 10, 11, 8}};
        for (double[] b : blobs) {
            Ellipse e = new Ellipse(b[0], b[1], b[2], b[3]);
            e.setFill(oil);
            art.getChildren().add(e);
        }
        sheen = new Ellipse(-4, -3, 17, 7);
        sheen.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#22d3ee", 0.6)), new Stop(0.5, Color.web("#a855f7", 0.5)), new Stop(1, Color.web("#ff2bd6", 0.6))));
        art.getChildren().add(sheen);
        node.getChildren().remove(0);
    }
}
