package ui;

import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Color;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import vehicles.Vehicle;
import vehicles.VehicleType;

public final class VehicleSprite extends Group {
    private static final double SUPERSAMPLE = 3;

    private final Rotate rotate = new Rotate(0, 0, 0);
    private final Rectangle shadow;
    private final Canvas bodyCanvas;
    private final ColorAdjust flash = new ColorAdjust(0.7, 0, 0.3, 0);
    private final ColorAdjust scorch = new ColorAdjust(0, -0.35, -0.28, 0);
    private final Rectangle[] frontWheels;
    private final Circle brakeL, brakeR;
    private final Polygon[] flames = new Polygon[2];
    private final Polygon[] flameCores = new Polygon[2];
    private final Polygon[] beams = new Polygon[2];
    private Circle sirenRed, sirenBlue;
    private final double length;

    public VehicleSprite(Vehicle v, Color ringColor) {
        length = v.getLength();
        double L = v.getLength(), W = v.getWidth();
        VehicleType type = v.getType();
        getTransforms().add(rotate);

        shadow = new Rectangle(-L / 2, -W / 2, L, W);
        shadow.setArcWidth(W * 0.7); shadow.setArcHeight(W * 0.7);
        shadow.setFill(Color.web("#000000", 0.30));
        getChildren().add(shadow);

        if (ringColor != null) {
            Ellipse ring = new Ellipse(0, 0, L * 0.62, Math.max(W * 0.95, 22));
            ring.setFill(Color.color(ringColor.getRed(), ringColor.getGreen(), ringColor.getBlue(), 0.14));
            ring.setStroke(Color.color(ringColor.getRed(), ringColor.getGreen(), ringColor.getBlue(), 0.85));
            ring.setStrokeWidth(2);
            getChildren().add(ring);
        }

        double[] wh = wheelSpec(type, L, W);
        boolean single = type == VehicleType.BIKE;
        int count = single ? 2 : 4;
        Rectangle[] wheels = new Rectangle[count];
        double[][] pos = single
                ? new double[][]{{wh[0], 0}, {wh[1], 0}}
                : new double[][]{{wh[0], -wh[2]}, {wh[0], wh[2]}, {wh[1], -wh[2]}, {wh[1], wh[2]}};
        for (int i = 0; i < count; i++) {
            Rectangle r = new Rectangle(-wh[3] / 2, -wh[4] / 2, wh[3], wh[4]);
            r.setArcWidth(wh[4] * 0.6); r.setArcHeight(wh[4] * 0.6);
            r.setFill(Color.web("#15171a"));
            r.setStroke(Color.web("#3a3f46"));
            r.setStrokeWidth(1.3);
            r.setTranslateX(pos[i][0]); r.setTranslateY(pos[i][1]);
            wheels[i] = r;
            getChildren().add(r);
        }
        frontWheels = single ? new Rectangle[]{wheels[0]} : new Rectangle[]{wheels[0], wheels[1]};

        double pad = 26;

        bodyCanvas = new Canvas((L + pad * 2) * SUPERSAMPLE, (W + pad * 2) * SUPERSAMPLE);
        bodyCanvas.setScaleX(1.0 / SUPERSAMPLE);
        bodyCanvas.setScaleY(1.0 / SUPERSAMPLE);
        bodyCanvas.setTranslateX(-(L + pad * 2) * SUPERSAMPLE / 2);
        bodyCanvas.setTranslateY(-(W + pad * 2) * SUPERSAMPLE / 2);
        var gc = bodyCanvas.getGraphicsContext2D();
        gc.scale(SUPERSAMPLE, SUPERSAMPLE);
        gc.translate((L + pad * 2) / 2, (W + pad * 2) / 2);
        VehiclePainter.paint(gc, type, L, W, Color.web(v.getColorHex()));
        getChildren().add(bodyCanvas);

        RadialGradient glow = new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ff3b30", 0.95)), new Stop(1, Color.web("#ff3b30", 0)));
        brakeL = new Circle(-L / 2 - 2, -W / 2 + 6, 8, glow);
        brakeR = new Circle(-L / 2 - 2, W / 2 - 6, 8, glow);
        brakeL.setVisible(false); brakeR.setVisible(false);
        getChildren().addAll(brakeL, brakeR);

        for (int i = 0; i < 2; i++) {
            flames[i] = new Polygon(0, -5, -26, 0, 0, 5);
            flames[i].setFill(Color.web("#38bdf8", 0.85));
            flameCores[i] = new Polygon(0, -2.5, -14, 0, 0, 2.5);
            flameCores[i].setFill(Color.WHITE);
            double y = (i == 0 ? -1 : 1) * (type == VehicleType.BIKE ? 0 : W * 0.24);
            for (Polygon p : new Polygon[]{flames[i], flameCores[i]}) { p.setTranslateX(-L / 2 - 1); p.setTranslateY(y); p.setVisible(false); }
            getChildren().addAll(flames[i], flameCores[i]);
        }
        if (type == VehicleType.BIKE) { flames[1].setManaged(false); }

        for (int i = 0; i < 2; i++) {
            double s = i == 0 ? -1 : 1, y0 = s * (W / 2 - 6.5);
            Polygon b = new Polygon(L / 2 - 2, y0 - 3, L / 2 + 115, y0 + (s < 0 ? -32 : -14), L / 2 + 115, y0 + (s < 0 ? 14 : 32), L / 2 - 2, y0 + 3);
            b.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#fff3b0", 0.50)), new Stop(1, Color.web("#fff3b0", 0))));
            b.setBlendMode(BlendMode.ADD);
            b.setVisible(false);
            beams[i] = b;
            getChildren().add(0, b);
        }
        if (type == VehicleType.POLICE_CAR) {
            sirenRed = siren(-L * 0.04, -W * 0.20, "#ff2a2a");
            sirenBlue = siren(-L * 0.04, W * 0.20, "#2a6bff");
        }
    }

    private Circle siren(double x, double y, String color) {
        Circle c = new Circle(x, y, 15, new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(color, 0.95)), new Stop(1, Color.web(color, 0))));
        c.setBlendMode(BlendMode.ADD);
        getChildren().add(c);
        return c;
    }

    public void setHeadlights(boolean on) { for (Polygon b : beams) b.setVisible(on); }

    private static double[] wheelSpec(VehicleType t, double L, double W) {
        return switch (t) {
            case MONSTER_TRUCK -> new double[]{L * 0.28, -L * 0.28, W / 2 + 3, L * 0.34, 15};
            case FORMULA_CAR -> new double[]{L * 0.30, -L * 0.32, W / 2 + 3, L * 0.22, 10};
            case GO_KART -> new double[]{L * 0.30, -L * 0.30, W / 2 + 1, L * 0.30, 10};
            case DRAGSTER -> new double[]{L * 0.34, -L * 0.30, W / 2 + 2, L * 0.13, 6};
            case BUGGY -> new double[]{L * 0.30, -L * 0.30, W / 2 + 2, L * 0.28, 11};
            case BIKE -> new double[]{L * 0.33, -L * 0.33, 0, L * 0.30, 6};
            case TRUCK -> new double[]{L * 0.30, -L * 0.26, W / 2, L * 0.20, 8};
            case RANGE_ROVER -> new double[]{L * 0.30, -L * 0.30, W / 2, L * 0.24, 9};
            default -> new double[]{L * 0.30, -L * 0.30, W / 2, L * 0.22, 8};
        };
    }

    public void sync(Vehicle v, boolean braking, double time) {
        setPose(v.getX(), v.getY(), v.getHeading(), v.getSteering());
        double f = v.getCollisionFlash();
        bodyCanvas.setEffect(f > 0 ? flash : (v.getDamage() >= 50 ? scorch : null));
        brakeL.setVisible(braking); brakeR.setVisible(braking);
        boolean boosting = v.getBoostTimer() > 0;
        double flick = 0.75 + 0.35 * Math.sin(time * 55) * Math.cos(time * 31);
        for (int i = 0; i < 2; i++) {
            boolean show = boosting && !(i == 1 && v.getType() == VehicleType.BIKE);
            flames[i].setVisible(show); flameCores[i].setVisible(show);
            flames[i].setScaleX(flick); flameCores[i].setScaleX(flick);
        }
        if (sirenRed != null) {
            boolean phase = ((long) (time * 7)) % 2 == 0;
            sirenRed.setVisible(phase);
            sirenBlue.setVisible(!phase);
        }
        setOpacity(v.getOilTimer() > 0 ? 0.82 : 1.0);
    }

    public void setPose(double x, double y, double heading, double steering) {
        setTranslateX(x);
        setTranslateY(y);
        rotate.setAngle(Math.toDegrees(heading));
        shadow.setTranslateX(4 * Math.cos(heading) + 6 * Math.sin(heading));
        shadow.setTranslateY(-4 * Math.sin(heading) + 6 * Math.cos(heading));
        for (Rectangle w : frontWheels) w.setRotate(steering * 28);
    }

    public double getVehicleLength() { return length; }
}
