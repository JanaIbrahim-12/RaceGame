package ui;

import app.GameConfig;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import tracks.Gate;
import tracks.StartPosition;
import tracks.Track;
import tracks.TrackGeometry;
import tracks.TrackTheme;
import java.util.Random;

public final class TrackRenderer {
    private TrackRenderer() {}

    private record Palette(Color ground, Color groundAlt, Color runoff, Color wallA, Color wallB,
                           Color asphalt, Color kerbA, Color kerbB, Color line) {}

    private static Palette palette(TrackTheme t) {
        return switch (t) {
            case GREEN_VALLEY -> new Palette(c("#3f8f4b"), c("#46984f"), c("#6fb36a"), c("#eceff1"), c("#d6453b"),
                    c("#3a3d42"), c("#f2f2f2"), c("#d6453b"), c("#f4f4f4"));
            case DESERT_SPEEDWAY -> new Palette(c("#d9b36a"), c("#d1a95e"), c("#c89a56"), c("#a8652a"), c("#7d4719"),
                    c("#4a4036"), c("#f0e2c0"), c("#c4572a"), c("#f0e2c0"));
            case NEON_CITY -> new Palette(c("#0b0c18"), c("#0e1020"), c("#171a33"), c("#ff2bd6"), c("#22d3ee"),
                    c("#1c1e2d"), c("#22d3ee"), c("#ff2bd6"), c("#bdf6ff"));
            case SNOW_MOUNTAIN -> new Palette(c("#e8eef5"), c("#dde6ef"), c("#c9d9ea"), c("#5b7c99"), c("#8fb3d1"),
                    c("#59646d"), c("#f4f8fc"), c("#3b82c4"), c("#f4f8fc"));
            case MAGMA_RUN -> new Palette(c("#1a1112"), c("#231517"), c("#33201f"), c("#ff6a1a"), c("#1a0f0f"),
                    c("#2c282b"), c("#ffb347"), c("#b91c1c"), c("#ffe2b8"));
            case CORAL_BAY -> new Palette(c("#1fb5c9"), c("#2ac0d3"), c("#f1dca7"), c("#ffffff"), c("#ff7f50"),
                    c("#4b5563"), c("#ffffff"), c("#ff7f50"), c("#ffffff"));
            case REDWOOD_PASS -> new Palette(c("#3b2a1a"), c("#44311f"), c("#6b4f2a"), c("#7c4a1e"), c("#4a2c10"),
                    c("#8a6a44"), c("#d6b88a"), c("#6b4f2a"), c("#e9d8b4"));
            case INDUSTRIAL_CIRCUIT -> new Palette(c("#4a4d52"), c("#44474c"), c("#5d6065"), c("#f2c200"), c("#1b1b1b"),
                    c("#25282c"), c("#d9d9d9"), c("#7b7f85"), c("#e9e9e9"));
        };
    }

    private static Color c(String hex) { return Color.web(hex); }

    public static Canvas createCanvas(Track track) {
        Canvas canvas = new Canvas(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        draw(canvas.getGraphicsContext2D(), track);
        return canvas;
    }

    public static Canvas thumbnail(Track track, double width) {
        double s = width / GameConfig.WORLD_WIDTH;
        Canvas canvas = new Canvas(width, GameConfig.WORLD_HEIGHT * s);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.save();
        gc.scale(s, s);
        draw(gc, track);
        gc.restore();
        return canvas;
    }

    public static void draw(GraphicsContext gc, Track track) {
        TrackGeometry g = track.getGeometry();
        int n = g.sampleCount();
        double[] xs = new double[n], ys = new double[n];
        for (int i = 0; i < n; i++) { xs[i] = g.sampleX(i); ys[i] = g.sampleY(i); }
        Palette p = palette(track.getTheme());
        double half = track.getRoadHalfWidth(), wall = track.getWallDistance();

        gc.setFill(p.ground);
        gc.fillRect(0, 0, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        decorateGround(gc, track, p);

        gc.setLineJoin(StrokeLineJoin.ROUND);
        gc.setLineCap(StrokeLineCap.BUTT);
        stroke(gc, xs, ys, p.wallA, 2 * wall + 16, null);
        stroke(gc, xs, ys, p.wallB, 2 * wall + 16, new double[]{24, 24});
        stroke(gc, xs, ys, Color.web("#000000", 0.28), 2 * wall, null);
        stroke(gc, xs, ys, p.runoff, 2 * wall - 8, null);
        stroke(gc, xs, ys, p.kerbA, 2 * half + 14, null);
        stroke(gc, xs, ys, p.kerbB, 2 * half + 14, new double[]{16, 16});
        stroke(gc, xs, ys, p.asphalt, 2 * half, null);
        stroke(gc, xs, ys, p.line, 2 * half - 8, null);
        stroke(gc, xs, ys, p.asphalt, 2 * half - 14, null);
        stroke(gc, xs, ys, Color.web("#000000", 0.10), 34, null);
        stroke(gc, xs, ys, Color.color(p.line.getRed(), p.line.getGreen(), p.line.getBlue(), 0.55), 3, new double[]{26, 24});
        gc.setLineDashes((double[]) null);

        gc.setStroke(Color.web("#ffffff", 0.5));
        gc.setLineWidth(2);
        for (int i = 0; i < 2; i++) {
            StartPosition sp = track.getStart(i);
            gc.save();
            gc.translate(sp.getX(), sp.getY());
            gc.rotate(Math.toDegrees(sp.getHeadingRad()));
            gc.strokeRect(-34, -19, 68, 38);
            gc.restore();
        }
        Gate f = track.getFinishLine();
        gc.save();
        gc.translate(f.getX(), f.getY());
        gc.rotate(Math.toDegrees(f.getAngle()));
        int cols = (int) Math.ceil(2 * half / 8);
        for (int r = 0; r < 3; r++)
            for (int col = 0; col < cols; col++) {
                gc.setFill((r + col) % 2 == 0 ? Color.web("#f5f5f5") : Color.web("#151515"));
                gc.fillRect(-12 + r * 8, -half + col * 8, 8, 8);
            }
        gc.restore();
    }

    private static void stroke(GraphicsContext gc, double[] xs, double[] ys, Color color, double width, double[] dashes) {
        gc.setStroke(color);
        gc.setLineWidth(width);
        gc.setLineDashes(dashes);
        gc.strokePolygon(xs, ys, xs.length);
    }

    private static void decorateGround(GraphicsContext gc, Track track, Palette p) {
        TrackTheme theme = track.getTheme();
        Random rng = new Random(theme.ordinal() * 977L + 5);
        double w = GameConfig.WORLD_WIDTH, h = GameConfig.WORLD_HEIGHT;
        switch (theme) {
            case MAGMA_RUN -> {
                gc.setFill(Color.web("#2a1b1d", 0.8));
                for (int i = 0; i < 70; i++) gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 14 + rng.nextDouble() * 46, 10 + rng.nextDouble() * 30);
                for (int i = 0; i < 7; i++) {
                    double x = rng.nextDouble() * w, y = rng.nextDouble() * h, r = 50 + rng.nextDouble() * 60;
                    gc.setFill(new RadialGradient(0, 0, x, y, r, false, CycleMethod.NO_CYCLE,
                            new Stop(0, Color.web("#ffd27a")), new Stop(0.35, Color.web("#ff6a1a")), new Stop(1, Color.web("#7a1d0a", 0))));
                    gc.fillOval(x - r, y - r, 2 * r, 1.4 * r);
                }
                gc.setLineCap(StrokeLineCap.ROUND);
                for (int i = 0; i < 34; i++) {
                    double x = rng.nextDouble() * w, y = rng.nextDouble() * h;
                    double[] px = new double[5], py = new double[5];
                    for (int k = 0; k < 5; k++) { px[k] = x; py[k] = y; x += (rng.nextDouble() - 0.5) * 70; y += (rng.nextDouble() - 0.5) * 50; }
                    gc.setStroke(Color.web("#ff5a1f", 0.55)); gc.setLineWidth(3); gc.strokePolyline(px, py, 5);
                    gc.setStroke(Color.web("#ffd27a", 0.55)); gc.setLineWidth(1); gc.strokePolyline(px, py, 5);
                }
            }
            case CORAL_BAY -> {
                gc.setStroke(Color.web("#7ee0ea", 0.35));
                gc.setLineWidth(3);
                for (int i = 0; i < 160; i++) gc.strokeArc(rng.nextDouble() * w, rng.nextDouble() * h, 26 + rng.nextDouble() * 30, 10, 0, 180, ArcType.OPEN);
                gc.setFill(Color.web("#ffffff", 0.45));
                for (int i = 0; i < 120; i++) gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 3, 2);
                for (int i = 0; i < 6; i++) {
                    double x = rng.nextDouble() * w, y = rng.nextDouble() * h, rw = 50 + rng.nextDouble() * 70, rh = 26 + rng.nextDouble() * 30;
                    gc.setFill(Color.web("#a7e8ee", 0.7)); gc.fillOval(x - 8, y - 8, rw + 16, rh + 16);
                    gc.setFill(Color.web("#f1dca7")); gc.fillOval(x, y, rw, rh);
                }
            }
            case REDWOOD_PASS -> {
                Color[] leaf = {c("#c2410c"), c("#b45309"), c("#a16207"), c("#7c2d12")};
                for (int i = 0; i < 160; i++) {
                    Color lc = leaf[rng.nextInt(leaf.length)];
                    gc.setFill(Color.color(lc.getRed(), lc.getGreen(), lc.getBlue(), 0.28));
                    gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 12 + rng.nextDouble() * 22, 8 + rng.nextDouble() * 14);
                }
                double clear = track.getWallDistance() + 34;
                for (int i = 0; i < 260; i++) {
                    double x = rng.nextDouble() * w, y = rng.nextDouble() * h, r = 18 + rng.nextDouble() * 18;
                    if (track.probe(x, y).dist() < clear + r) continue;
                    gc.setFill(Color.web("#000000", 0.25)); gc.fillOval(x - r + 5, y - r + 7, 2 * r, 2 * r);
                    gc.setFill(Color.web("#14532d")); gc.fillOval(x - r, y - r, 2 * r, 2 * r);
                    gc.setFill(Color.web("#1f7a45")); gc.fillOval(x - r * 0.7, y - r * 0.75, r * 1.1, r * 1.1);
                    gc.setFill(Color.web("#3da35d", 0.6)); gc.fillOval(x - r * 0.45, y - r * 0.55, r * 0.5, r * 0.5);
                }
            }
            case GREEN_VALLEY -> {
                gc.setFill(Color.color(p.groundAlt.getRed(), p.groundAlt.getGreen(), p.groundAlt.getBlue(), 0.7));
                for (double x = 0; x < w; x += 80) gc.fillRect(x, 0, 40, h);
                gc.setFill(Color.web("#1d4d27", 0.12));
                for (int i = 0; i < 260; i++) gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 7, 3.5);
            }
            case DESERT_SPEEDWAY -> {
                gc.setStroke(Color.web("#c79a4f", 0.35));
                for (int i = 0; i < 22; i++) {
                    gc.setLineWidth(8 + rng.nextDouble() * 14);
                    gc.strokeArc(rng.nextDouble() * w - 250, rng.nextDouble() * h - 60, 500 + rng.nextDouble() * 200, 140, 0, 180, ArcType.OPEN);
                }
                gc.setFill(Color.web("#b8873f", 0.35));
                for (int i = 0; i < 380; i++) gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 3, 2);
            }
            case NEON_CITY -> {
                gc.setStroke(Color.web("#1d2147", 0.8));
                gc.setLineWidth(1);
                for (double x = 0; x <= w; x += 40) gc.strokeLine(x, 0, x, h);
                for (double y = 0; y <= h; y += 40) gc.strokeLine(0, y, w, y);
                for (int i = 0; i < 46; i++) {
                    gc.setFill(Color.web(i % 2 == 0 ? "#22d3ee" : "#ff2bd6", 0.22));
                    gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 6, 6);
                }
            }
            case SNOW_MOUNTAIN -> {
                gc.setFill(Color.web("#cfdcea", 0.55));
                for (int i = 0; i < 40; i++) gc.fillOval(rng.nextDouble() * w - 60, rng.nextDouble() * h - 40, 70 + rng.nextDouble() * 120, 40 + rng.nextDouble() * 60);
                gc.setFill(Color.web("#ffffff", 0.9));
                for (int i = 0; i < 380; i++) { double r = 1 + rng.nextDouble() * 2; gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, r, r); }
            }
            case INDUSTRIAL_CIRCUIT -> {
                gc.setStroke(Color.web("#000000", 0.22));
                gc.setLineWidth(2);
                for (double x = 0; x <= w; x += 64) gc.strokeLine(x, 0, x, h);
                for (double y = 0; y <= h; y += 64) gc.strokeLine(0, y, w, y);
                gc.setFill(Color.web("#1c1e21", 0.25));
                for (int i = 0; i < 16; i++) gc.fillOval(rng.nextDouble() * w, rng.nextDouble() * h, 40 + rng.nextDouble() * 60, 24 + rng.nextDouble() * 36);
            }
        }
    }
}
