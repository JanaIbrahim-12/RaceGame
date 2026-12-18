package ui;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import vehicles.VehicleType;

final class VehiclePainter {
    private static final Color GLASS_TOP = Color.web("#0e1c29");
    private static final Color GLASS_BOTTOM = Color.web("#27465e");

    private VehiclePainter() {}

    static void paint(GraphicsContext gc, VehicleType type, double L, double W, Color base) {
        switch (type) {
            case TRUCK -> truck(gc, L, W, base);
            case MONSTER_TRUCK -> monster(gc, L, W, base);
            case BIKE -> bike(gc, L, W, base);
            case FORMULA_CAR -> formula(gc, L, W, base);
            case BUGGY -> buggy(gc, L, W, base);
            case GO_KART -> kart(gc, L, W, base);
            case POLICE_CAR -> police(gc, L, W, base);
            case DRAGSTER -> dragster(gc, L, W, base);
            case TESLA -> tesla(gc, L, W, base);
            case RANGE_ROVER -> rangeRover(gc, L, W, base);
            default -> car(gc, type, L, W, base);
        }
    }

    private static Color lighten(Color c, double d) {
        return Color.color(clamp(c.getRed() + d), clamp(c.getGreen() + d), clamp(c.getBlue() + d));
    }

    private static double clamp(double v) {
        return Math.max(0, Math.min(1, v));
    }

    private static LinearGradient body(Color base, double W) {
        return new LinearGradient(0, -W / 2, 0, W / 2, false, CycleMethod.NO_CYCLE,
                new Stop(0, lighten(base, -0.12)), new Stop(0.45, lighten(base, 0.14)), new Stop(1, lighten(base, -0.16)));
    }

    private static LinearGradient glass(double W) {
        return new LinearGradient(0, -W / 2, 0, W / 2, false, CycleMethod.NO_CYCLE, new Stop(0, GLASS_TOP), new Stop(1, GLASS_BOTTOM));
    }

    private static void rr(GraphicsContext gc, double x, double y, double w, double h, double arc) {
        gc.fillRoundRect(x, y, w, h, arc, arc);
    }

    private static void rim(GraphicsContext gc, Color base) {
        gc.setStroke(lighten(base, 0.38));
        gc.setLineWidth(1.4);
    }

    private static void lights(GraphicsContext gc, double L, double W, boolean tail) {
        gc.setFill(Color.web("#fff3b0"));
        rr(gc, L / 2 - 4, -W / 2 + 3, 4, 7, 2); rr(gc, L / 2 - 4, W / 2 - 10, 4, 7, 2);
        if (tail) {
            gc.setFill(Color.web("#ff3b30"));
            rr(gc, -L / 2, -W / 2 + 3, 3, 7, 2); rr(gc, -L / 2, W / 2 - 10, 3, 7, 2);
        }
    }

    private static void mirrors(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(lighten(base, -0.15));
        rr(gc, L * 0.10, -W / 2 - 2.5, 5, 3.5, 2); rr(gc, L * 0.10, W / 2 - 1, 5, 3.5, 2);
    }

    private static void car(GraphicsContext gc, VehicleType type, double L, double W, Color base) {
        gc.setFill(body(base, W));
        if (type == VehicleType.SUPERCAR) {
            double[] xs = {L / 2, L * 0.30, L * 0.05, -L * 0.35, -L / 2, -L / 2, -L * 0.35, L * 0.05, L * 0.30, L / 2};
            double[] ys = {-W * 0.26, -W * 0.46, -W / 2, -W / 2, -W * 0.40, W * 0.40, W / 2, W / 2, W * 0.46, W * 0.26};
            gc.fillPolygon(xs, ys, xs.length);
            rim(gc, base);
            gc.strokePolygon(xs, ys, xs.length);
        } else {
            double arc = type == VehicleType.MUSCLE_CAR ? W * 0.4 : W * 0.75;
            rr(gc, -L / 2, -W / 2, L, W, arc);
            rim(gc, base);
            gc.strokeRoundRect(-L / 2, -W / 2, L, W, arc, arc);
        }

        switch (type) {
            case SPORTS_CAR -> { gc.setFill(Color.web("#ffffff", 0.9)); gc.fillRect(-L / 2 + 3, -5, L - 8, 3); gc.fillRect(-L / 2 + 3, 2, L - 8, 3); }
            case MUSCLE_CAR -> { gc.setFill(Color.web("#111111", 0.85)); gc.fillRect(-L / 2 + 2, -6, L - 6, 4); gc.fillRect(-L / 2 + 2, 2, L - 6, 4); }
            case STREET_RACER -> { gc.setFill(Color.web("#ffffff", 0.75)); gc.fillRect(-L / 2 + 3, -1.5, L - 8, 3); }
            case RALLY_CAR -> { gc.setFill(Color.web("#14213d", 0.9)); gc.fillRect(-L / 2 + 3, -W / 2 + 2, L - 8, 3); gc.fillRect(-L / 2 + 3, W / 2 - 5, L - 8, 3); }
            case DRIFT_CAR -> { gc.setFill(Color.web("#ffffff", 0.75)); gc.fillPolygon(new double[]{-L * 0.3, -L * 0.1, L * 0.05, -L * 0.15}, new double[]{-W / 2 + 2, -W / 2 + 2, -W / 2 + 7, -W / 2 + 7}, 4);
                gc.fillPolygon(new double[]{-L * 0.3, -L * 0.1, L * 0.05, -L * 0.15}, new double[]{W / 2 - 2, W / 2 - 2, W / 2 - 7, W / 2 - 7}, 4); }
            case ELECTRIC_CAR -> { gc.setFill(Color.web("#ffffff", 0.35)); gc.fillRect(-L / 2 + 4, -1, L - 10, 2); }
            default -> { }
        }

        double cx = type == VehicleType.MUSCLE_CAR ? -L * 0.12 : -L * 0.16;
        double cw = type == VehicleType.ELECTRIC_CAR ? L * 0.46 : L * 0.36;
        gc.setFill(glass(W));
        rr(gc, cx, -W / 2 + 4.5, cw, W - 9, 9);
        gc.setFill(body(base, W));
        rr(gc, cx + 4, -W / 2 + 7, cw - 11, W - 14, 6);
        gc.setFill(Color.web("#ffffff", 0.16));
        gc.fillPolygon(new double[]{cx + cw - 5, cx + cw - 1, cx + cw - 1, cx + cw - 5}, new double[]{-W / 2 + 6, -W / 2 + 6, -1, -W / 2 + 12}, 4);

        switch (type) {
            case SPORTS_CAR, STREET_RACER -> { gc.setFill(Color.web("#14161a")); rr(gc, -L / 2 - 2, -W / 2 + 2, 5, W - 4, 2); }
            case SUPERCAR -> { gc.setFill(Color.web("#0b0b0e")); rr(gc, -L / 2 - 3, -W / 2 + 1, 6, W - 2, 2);
                rr(gc, -L * 0.08, -W / 2 + 2, 7, 3, 1); rr(gc, -L * 0.08, W / 2 - 5, 7, 3, 1); }
            case MUSCLE_CAR -> { gc.setFill(Color.web("#0d0d0d")); rr(gc, L * 0.24, -W * 0.20, L * 0.16, W * 0.40, 4); }
            case RALLY_CAR -> { gc.setFill(Color.web("#1a1a1a")); rr(gc, cx + 6, -4, 9, 8, 3);
                gc.setFill(Color.web("#fff3b0")); for (int i = 0; i < 4; i++) gc.fillOval(cx + cw - 3, -W / 2 + 7 + i * 6.5, 3.5, 3.5);
                gc.setFill(Color.WHITE); gc.fillOval(L * 0.26, -5, 10, 10); }
            case DRIFT_CAR -> { gc.setFill(Color.web("#101014")); rr(gc, -L / 2 - 5, -W / 2 - 4, 8, W + 8, 2);
                gc.setFill(Color.web("#ff2bd6")); gc.fillRect(-L / 2 - 5, -W / 2 - 4, 8, 2); gc.fillRect(-L / 2 - 5, W / 2 + 2, 8, 2); }
            case ELECTRIC_CAR -> { gc.setFill(Color.web("#22d3ee")); rr(gc, L / 2 - 3, -W / 2 + 4, 3, W - 8, 1.5); }
            default -> { }
        }
        lights(gc, L, W, true);
        mirrors(gc, L, W, base);
        if (type != VehicleType.ELECTRIC_CAR) {
            gc.setFill(Color.web("#2b2d31"));
            gc.fillOval(-L / 2 - 1.5, -W * 0.28, 4, 4); gc.fillOval(-L / 2 - 1.5, W * 0.28 - 4, 4, 4);
        }
    }

    private static void teslaOutline(GraphicsContext gc, double hl, double hw) {
        gc.beginPath();
        gc.moveTo(hl, 0);
        gc.bezierCurveTo(hl, -hw * 0.46, hl * 0.90, -hw * 0.80, hl * 0.58, -hw * 0.93);
        gc.bezierCurveTo(hl * 0.30, -hw, -hl * 0.30, -hw, -hl * 0.62, -hw * 0.93);
        gc.bezierCurveTo(-hl * 0.90, -hw * 0.86, -hl, -hw * 0.80, -hl, -hw * 0.56);
        gc.bezierCurveTo(-hl * 1.02, -hw * 0.20, -hl * 1.02, hw * 0.20, -hl, hw * 0.56);
        gc.bezierCurveTo(-hl, hw * 0.80, -hl * 0.90, hw * 0.86, -hl * 0.62, hw * 0.93);
        gc.bezierCurveTo(-hl * 0.30, hw, hl * 0.30, hw, hl * 0.58, hw * 0.93);
        gc.bezierCurveTo(hl * 0.90, hw * 0.80, hl, hw * 0.46, hl, 0);
        gc.closePath();
    }

    private static void teslaGlass(GraphicsContext gc, double hl, double hw) {
        gc.beginPath();
        gc.moveTo(hl * 0.46, 0);
        gc.bezierCurveTo(hl * 0.46, -hw * 0.52, hl * 0.40, -hw * 0.70, hl * 0.30, -hw * 0.72);
        gc.bezierCurveTo(hl * 0.10, -hw * 0.76, -hl * 0.22, -hw * 0.74, -hl * 0.44, -hw * 0.68);
        gc.bezierCurveTo(-hl * 0.58, -hw * 0.64, -hl * 0.66, -hw * 0.52, -hl * 0.66, -hw * 0.30);
        gc.bezierCurveTo(-hl * 0.67, -hw * 0.12, -hl * 0.67, hw * 0.12, -hl * 0.66, hw * 0.30);
        gc.bezierCurveTo(-hl * 0.66, hw * 0.52, -hl * 0.58, hw * 0.64, -hl * 0.44, hw * 0.68);
        gc.bezierCurveTo(-hl * 0.22, hw * 0.74, hl * 0.10, hw * 0.76, hl * 0.30, hw * 0.72);
        gc.bezierCurveTo(hl * 0.40, hw * 0.70, hl * 0.46, hw * 0.52, hl * 0.46, 0);
        gc.closePath();
    }

    private static void tesla(GraphicsContext gc, double L, double W, Color base) {
        double hl = L / 2, hw = W / 2;

        teslaOutline(gc, hl, hw);
        gc.setFill(body(base, W));
        gc.fill();
        gc.setFill(new LinearGradient(-hl, 0, hl, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#c9d2e0", 0.55)), new Stop(0.5, Color.web("#ffffff", 0.0)), new Stop(1, Color.web("#dfe6f2", 0.45))));
        gc.fill();
        gc.setStroke(Color.web("#a3adba"));
        gc.setLineWidth(1.1);
        gc.stroke();

        gc.setStroke(Color.web("#8e98a6", 0.55));
        gc.setLineWidth(0.7);
        for (int side = -1; side <= 1; side += 2) {
            gc.beginPath();
            gc.moveTo(hl * 0.34, side * hw * 0.62);
            gc.quadraticCurveTo(hl * 0.62, side * hw * 0.60, hl * 0.80, side * hw * 0.34);
            gc.stroke();
            gc.strokeLine(hl * 0.02, side * hw * 0.80, hl * 0.02, side * hw * 0.93);
            gc.strokeLine(-hl * 0.32, side * hw * 0.80, -hl * 0.32, side * hw * 0.93);
        }
        gc.beginPath();
        gc.moveTo(-hl * 0.72, -hw * 0.62);
        gc.quadraticCurveTo(-hl * 0.80, 0, -hl * 0.72, hw * 0.62);
        gc.stroke();

        gc.setFill(Color.web("#0a1119"));
        teslaGlass(gc, hl, hw);
        gc.setFill(new LinearGradient(0, -hw, 0, hw, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0a121b")), new Stop(0.5, Color.web("#1d3345")), new Stop(1, Color.web("#0b141d"))));
        gc.fill();
        gc.setStroke(Color.web("#cfd6df", 0.9));
        gc.setLineWidth(0.8);
        gc.stroke();

        gc.setStroke(Color.web("#4b6b86", 0.55));
        gc.setLineWidth(0.7);
        gc.strokeLine(hl * 0.12, -hw * 0.70, hl * 0.12, hw * 0.70);
        gc.strokeLine(-hl * 0.46, -hw * 0.62, -hl * 0.46, hw * 0.62);

        gc.setFill(Color.web("#ffffff", 0.14));
        gc.fillPolygon(new double[]{hl * 0.38, hl * 0.30, hl * 0.02, hl * 0.10},
                new double[]{-hw * 0.20, -hw * 0.62, -hw * 0.60, -hw * 0.16}, 4);
        gc.fillPolygon(new double[]{-hl * 0.14, -hl * 0.24, -hl * 0.50, -hl * 0.40},
                new double[]{hw * 0.12, hw * 0.52, hw * 0.46, hw * 0.08}, 4);

        for (int side = -1; side <= 1; side += 2) {
            gc.setFill(Color.web("#9fd8ff", 0.45));
            gc.fillPolygon(new double[]{hl - 1.6, hl * 0.70, hl * 0.68, hl - 3.6},
                    new double[]{side * hw * 0.22, side * hw * 0.62, side * hw * 0.50, side * hw * 0.14}, 4);
            gc.setFill(Color.web("#f4fbff"));
            gc.fillPolygon(new double[]{hl - 2.0, hl * 0.72, hl * 0.70, hl - 3.6},
                    new double[]{side * hw * 0.24, side * hw * 0.58, side * hw * 0.50, side * hw * 0.17}, 4);
        }

        gc.setFill(Color.web("#14090b", 0.75));
        rr(gc, -hl + 1.0, -hw * 0.56, 4.0, hw * 1.12, 1.6);
        gc.setFill(Color.web("#ff2d3a"));
        rr(gc, -hl + 1.2, -hw * 0.52, 2.4, hw * 1.04, 1.2);
        gc.setFill(Color.web("#ffb3b8", 0.9));
        gc.fillRect(-hl + 1.8, -hw * 0.40, 0.8, hw * 0.80);

        gc.setFill(Color.web("#d9dfe7"));
        rr(gc, hl * 0.22, -hw - 2.6, 5, 3.6, 2);
        rr(gc, hl * 0.22, hw - 1.0, 5, 3.6, 2);
        gc.setStroke(Color.web("#8e98a6"));
        gc.setLineWidth(0.7);
        gc.strokeRoundRect(hl * 0.22, -hw - 2.6, 5, 3.6, 2, 2);
        gc.strokeRoundRect(hl * 0.22, hw - 1.0, 5, 3.6, 2, 2);
    }

    private static double glyphWidth(char c) {
        return switch (c) {
            case 'R' -> 0.64;
            case 'A', 'V', 'O' -> 0.76;
            case 'N' -> 0.68;
            case 'G' -> 0.74;
            case 'E' -> 0.55;
            case 'L' -> 0.52;
            case 'D' -> 0.70;
            default -> 0.45;
        };
    }

    private static void glyph(GraphicsContext gc, char c) {
        gc.beginPath();
        switch (c) {
            case 'R' -> {
                gc.moveTo(0, 1); gc.lineTo(0, 0); gc.lineTo(0.38, 0);
                gc.bezierCurveTo(0.68, 0, 0.68, 0.54, 0.38, 0.54); gc.lineTo(0, 0.54);
                gc.moveTo(0.34, 0.54); gc.lineTo(0.64, 1);
            }
            case 'A' -> {
                gc.moveTo(0, 1); gc.lineTo(0.38, 0); gc.lineTo(0.76, 1);
                gc.moveTo(0.14, 0.70); gc.lineTo(0.62, 0.70);
            }
            case 'N' -> {
                gc.moveTo(0, 1); gc.lineTo(0, 0); gc.lineTo(0.68, 1); gc.lineTo(0.68, 0);
            }
            case 'G' -> {
                gc.moveTo(0.70, 0.20);
                gc.bezierCurveTo(0.58, -0.04, 0.02, -0.06, 0.02, 0.50);
                gc.bezierCurveTo(0.02, 1.06, 0.64, 1.06, 0.72, 0.64);
                gc.lineTo(0.72, 0.54); gc.lineTo(0.40, 0.54);
            }
            case 'E' -> {
                gc.moveTo(0.55, 0); gc.lineTo(0, 0); gc.lineTo(0, 1); gc.lineTo(0.55, 1);
                gc.moveTo(0, 0.50); gc.lineTo(0.47, 0.50);
            }
            case 'O' -> {
                gc.moveTo(0.38, 0);
                gc.bezierCurveTo(0.59, 0, 0.76, 0.22, 0.76, 0.50);
                gc.bezierCurveTo(0.76, 0.78, 0.59, 1, 0.38, 1);
                gc.bezierCurveTo(0.17, 1, 0, 0.78, 0, 0.50);
                gc.bezierCurveTo(0, 0.22, 0.17, 0, 0.38, 0);
                gc.closePath();
            }
            case 'V' -> {
                gc.moveTo(0, 0); gc.lineTo(0.38, 1); gc.lineTo(0.76, 0);
            }
            case 'L' -> {
                gc.moveTo(0, 0); gc.lineTo(0, 1); gc.lineTo(0.52, 1);
            }
            case 'D' -> {
                gc.moveTo(0, 0); gc.lineTo(0, 1); gc.lineTo(0.28, 1);
                gc.bezierCurveTo(0.74, 1, 0.74, 0, 0.28, 0); gc.closePath();
            }
            default -> { }
        }
        gc.stroke();
    }

    private static void wordmark(GraphicsContext gc, String s, double cx, double cy, double angle,
                                 double h, double width, double stroke, Color color) {
        double sum = 0;
        for (int i = 0; i < s.length(); i++) sum += glyphWidth(s.charAt(i)) * h;
        double track = Math.max(0, (width - sum) / (s.length() - 1));
        gc.save();
        gc.translate(cx, cy);
        gc.rotate(angle);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.setLineJoin(StrokeLineJoin.ROUND);
        for (int pass = 0; pass < 2; pass++) {
            gc.setStroke(pass == 0 ? Color.web("#000000", 0.8) : color);
            double x = -(sum + track * (s.length() - 1)) / 2;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                double gw = glyphWidth(c) * h;
                if (c != ' ') {
                    gc.save();
                    gc.translate(x + (pass == 0 ? h * 0.07 : 0), -h / 2 + (pass == 0 ? h * 0.09 : 0));
                    gc.scale(h, h);
                    gc.setLineWidth(stroke);
                    glyph(gc, c);
                    gc.restore();
                }
                x += gw + track;
            }
        }
        gc.restore();
    }

    private static void rangeRoverOutline(GraphicsContext gc, double hl, double hw) {
        gc.beginPath();
        gc.moveTo(hl, 0);
        gc.bezierCurveTo(hl, -hw * 0.30, hl * 0.975, -hw * 0.56, hl * 0.90, -hw * 0.74);
        gc.bezierCurveTo(hl * 0.80, -hw * 0.92, hl * 0.64, -hw * 0.99, hl * 0.42, -hw);
        gc.bezierCurveTo(hl * 0.10, -hw, -hl * 0.30, -hw, -hl * 0.58, -hw * 0.97);
        gc.bezierCurveTo(-hl * 0.80, -hw * 0.93, -hl * 0.94, -hw * 0.80, -hl, -hw * 0.58);
        gc.bezierCurveTo(-hl * 1.02, -hw * 0.28, -hl * 1.02, hw * 0.28, -hl, hw * 0.58);
        gc.bezierCurveTo(-hl * 0.94, hw * 0.80, -hl * 0.80, hw * 0.93, -hl * 0.58, hw * 0.97);
        gc.bezierCurveTo(-hl * 0.30, hw, hl * 0.10, hw, hl * 0.42, hw);
        gc.bezierCurveTo(hl * 0.64, hw * 0.99, hl * 0.80, hw * 0.92, hl * 0.90, hw * 0.74);
        gc.bezierCurveTo(hl * 0.975, hw * 0.56, hl, hw * 0.30, hl, 0);
        gc.closePath();
    }

    private static void rangeRoverGlass(GraphicsContext gc, double hl, double hw) {
        gc.beginPath();
        gc.moveTo(hl * 0.32, -hw * 0.70);
        gc.quadraticCurveTo(hl * 0.42, 0, hl * 0.32, hw * 0.70);
        gc.bezierCurveTo(hl * 0.12, hw * 0.74, -hl * 0.26, hw * 0.72, -hl * 0.46, hw * 0.64);
        gc.bezierCurveTo(-hl * 0.60, hw * 0.58, -hl * 0.70, hw * 0.46, -hl * 0.72, hw * 0.28);
        gc.bezierCurveTo(-hl * 0.74, hw * 0.08, -hl * 0.74, -hw * 0.08, -hl * 0.72, -hw * 0.28);
        gc.bezierCurveTo(-hl * 0.70, -hw * 0.46, -hl * 0.60, -hw * 0.58, -hl * 0.46, -hw * 0.64);
        gc.bezierCurveTo(-hl * 0.26, -hw * 0.72, hl * 0.12, -hw * 0.74, hl * 0.32, -hw * 0.70);
        gc.closePath();
    }

    private static void rangeRoverRoof(GraphicsContext gc, double hl, double hw) {
        gc.beginPath();
        gc.moveTo(hl * 0.12, -hw * 0.50);
        gc.quadraticCurveTo(hl * 0.18, 0, hl * 0.12, hw * 0.50);
        gc.bezierCurveTo(-hl * 0.04, hw * 0.54, -hl * 0.26, hw * 0.52, -hl * 0.42, hw * 0.46);
        gc.bezierCurveTo(-hl * 0.54, hw * 0.40, -hl * 0.60, hw * 0.30, -hl * 0.61, hw * 0.18);
        gc.bezierCurveTo(-hl * 0.62, hw * 0.06, -hl * 0.62, -hw * 0.06, -hl * 0.61, -hw * 0.18);
        gc.bezierCurveTo(-hl * 0.60, -hw * 0.30, -hl * 0.54, -hw * 0.40, -hl * 0.42, -hw * 0.46);
        gc.bezierCurveTo(-hl * 0.26, -hw * 0.52, -hl * 0.04, -hw * 0.54, hl * 0.12, -hw * 0.50);
        gc.closePath();
    }

    private static void rangeRover(GraphicsContext gc, double L, double W, Color base) {
        double hl = L / 2, hw = W / 2;
        Color silver = Color.web("#eef1f5");

        rangeRoverOutline(gc, hl, hw);
        gc.setFill(new LinearGradient(0, -hw, 0, hw, false, CycleMethod.NO_CYCLE,
                new Stop(0, lighten(base, -0.05)), new Stop(0.28, lighten(base, 0.03)), new Stop(0.5, lighten(base, 0.07)),
                new Stop(0.72, lighten(base, 0.03)), new Stop(1, lighten(base, -0.05))));
        gc.fill();
        gc.setFill(new LinearGradient(-hl, 0, hl, 0, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffffff", 0.0)), new Stop(0.40, Color.web("#ffffff", 0.012)),
                new Stop(0.78, Color.web("#ffffff", 0.045)), new Stop(1, Color.web("#ffffff", 0.015))));
        gc.fill();
        gc.setStroke(Color.web("#3c4048"));
        gc.setLineWidth(0.9);
        gc.stroke();

        for (int side = -1; side <= 1; side += 2) {
            for (double wx : new double[]{hl * 0.60, -hl * 0.60}) {
                double ay = side < 0 ? -hw : hw - 5.4;
                gc.setFill(Color.web("#000000", 0.9));
                rr(gc, wx - hl * 0.25, ay, hl * 0.50, 5.4, 5);
            }
        }

        gc.setLineWidth(0.6);
        for (int side = -1; side <= 1; side += 2) {
            gc.setStroke(Color.web("#6d737d", 0.38));
            gc.beginPath();
            gc.moveTo(hl * 0.78, side * hw * 0.86);
            gc.bezierCurveTo(hl * 0.50, side * hw * 0.92, hl * 0.0, side * hw * 0.93, -hl * 0.50, side * hw * 0.91);
            gc.stroke();
        }

        for (int side = -1; side <= 1; side += 2) {
            gc.setLineWidth(1.0);
            gc.setStroke(Color.web("#000000", 0.85));
            gc.strokeLine(hl * 0.36, side * hw * 0.30, hl * 0.84, side * hw * 0.20);
            gc.setLineWidth(0.5);
            gc.setStroke(Color.web("#59606b", 0.55));
            gc.strokeLine(hl * 0.36, side * (hw * 0.30 - 0.9), hl * 0.84, side * (hw * 0.20 - 0.9));
        }

        for (int side = -1; side <= 1; side += 2) {
            double vy = side < 0 ? -hw * 0.94 : hw * 0.78;
            gc.setFill(Color.web("#050506"));
            rr(gc, hl * 0.10, vy, hl * 0.20, hw * 0.16, 1.2);
            gc.setStroke(Color.web("#8a909a", 0.7));
            gc.setLineWidth(0.5);
            gc.strokeRoundRect(hl * 0.10, vy, hl * 0.20, hw * 0.16, 1.2, 1.2);
            gc.setStroke(Color.web("#a9afb8", 0.65));
            gc.setLineWidth(0.4);
            for (int i = 1; i <= 3; i++) gc.strokeLine(hl * 0.10 + i * hl * 0.05, vy + 0.4, hl * 0.10 + i * hl * 0.05 - 0.6, vy + hw * 0.16 - 0.4);
        }

        gc.setStroke(Color.web("#2f3238", 0.9));
        gc.setLineWidth(0.5);
        for (int side = -1; side <= 1; side += 2) {
            for (double cx : new double[]{hl * 0.30, -hl * 0.12, -hl * 0.50})
                gc.strokeLine(cx, side * hw * 0.78, cx, side * hw * 0.97);
            gc.setFill(Color.web("#454a53"));
            for (double hx : new double[]{hl * 0.05, -hl * 0.33}) rr(gc, hx, side * hw * 0.90 - 0.4, hl * 0.09, 0.8, 0.4);
        }

        rangeRoverGlass(gc, hl, hw);
        gc.setFill(new LinearGradient(0, -hw, 0, hw, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#05080c")), new Stop(0.5, Color.web("#162532")), new Stop(1, Color.web("#05080c"))));
        gc.fill();
        gc.setStroke(Color.web("#8d939d", 0.7));
        gc.setLineWidth(0.6);
        gc.stroke();

        gc.setFill(Color.web("#ffffff", 0.13));
        gc.fillPolygon(new double[]{hl * 0.30, hl * 0.22, hl * 0.06, hl * 0.12},
                new double[]{-hw * 0.12, -hw * 0.66, -hw * 0.62, -hw * 0.08}, 4);

        gc.setStroke(Color.web("#020203", 0.95));
        gc.setLineWidth(0.7);
        gc.strokeLine(hl * 0.345, -hw * 0.62, hl * 0.345, -hw * 0.06);
        gc.strokeLine(hl * 0.345, hw * 0.06, hl * 0.345, hw * 0.62);
        gc.setFill(Color.web("#bcd9ee", 0.8));
        gc.fillOval(hl * 0.30, -hw * 0.40, 0.9, 0.9);
        gc.fillOval(hl * 0.30, hw * 0.40 - 0.9, 0.9, 0.9);

        rangeRoverRoof(gc, hl, hw);
        gc.setFill(Color.web("#020203"));
        gc.fill();
        gc.save();
        gc.translate(-hl * 0.25, 0);
        gc.scale(0.86, 0.78);
        gc.translate(hl * 0.25, 0);
        rangeRoverRoof(gc, hl, hw);
        gc.setFill(new LinearGradient(0, -hw, 0, hw, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#070b10")), new Stop(0.5, Color.web("#1b2d3d")), new Stop(1, Color.web("#070b10"))));
        gc.fill();
        gc.restore();
        gc.setFill(Color.web("#ffffff", 0.11));
        gc.fillPolygon(new double[]{hl * 0.04, -hl * 0.04, -hl * 0.34, -hl * 0.26},
                new double[]{-hw * 0.42, -hw * 0.02, -hw * 0.04, -hw * 0.44}, 4);
        gc.setStroke(Color.web("#0a141d", 0.9));
        gc.setLineWidth(0.6);
        gc.strokeLine(-hl * 0.18, -hw * 0.40, -hl * 0.18, hw * 0.40);
        gc.setStroke(Color.web("#4a525c", 0.8));
        gc.setLineWidth(0.5);
        rangeRoverRoof(gc, hl, hw);
        gc.stroke();

        for (int side = -1; side <= 1; side += 2) {
            gc.setStroke(Color.web("#050506"));
            gc.setLineWidth(1.6);
            gc.strokeLine(hl * 0.06, side * hw * 0.60, -hl * 0.50, side * hw * 0.55);
            gc.setStroke(Color.web("#8e949e", 0.7));
            gc.setLineWidth(0.4);
            gc.strokeLine(hl * 0.06, side * hw * 0.64, -hl * 0.50, side * hw * 0.59);
            gc.setStroke(Color.web("#010102"));
            gc.setLineWidth(1.3);
            gc.strokeLine(-hl * 0.12, side * hw * 0.73, -hl * 0.12, side * hw * 0.52);
        }

        gc.setFill(Color.web("#050506"));
        rr(gc, -hl * 0.74, -hw * 0.40, hl * 0.12, hw * 0.80, 2);
        gc.setStroke(Color.web("#69707a", 0.8));
        gc.setLineWidth(0.5);
        gc.strokeRoundRect(-hl * 0.74, -hw * 0.40, hl * 0.12, hw * 0.80, 2, 2);
        gc.setFill(Color.web("#ffffff", 0.14));
        gc.fillRect(-hl * 0.72, -hw * 0.34, 0.7, hw * 0.68);

        gc.setFill(Color.web("#0b0c0f"));
        gc.fillOval(-hl * 0.50, -1.2, 4.4, 2.4);
        gc.setStroke(Color.web("#7b818b", 0.8));
        gc.setLineWidth(0.35);
        gc.strokeOval(-hl * 0.50, -1.2, 4.4, 2.4);

        for (int side = -1; side <= 1; side += 2) {
            double my = side < 0 ? -hw - 3.6 : hw - 0.2;
            gc.setStroke(Color.web("#050506"));
            gc.setLineWidth(1.4);
            gc.strokeLine(hl * 0.30, side * (hw - 0.6), hl * 0.28, side * (hw + 1.0));
            gc.setFill(Color.web("#08080a"));
            rr(gc, hl * 0.22, my, 6.4, 3.8, 2.6);
            gc.setStroke(Color.web("#59606a"));
            gc.setLineWidth(0.5);
            gc.strokeRoundRect(hl * 0.22, my, 6.4, 3.8, 2.6, 2.6);
            gc.setFill(Color.web("#ffffff", 0.16));
            rr(gc, hl * 0.22 + 1.2, my + (side < 0 ? 0.6 : 1.6), 3.4, 1.2, 0.6);
            gc.setFill(Color.web("#ffb347"));
            gc.fillRect(hl * 0.22 + 5.0, side < 0 ? my + 0.9 : my + 2.1, 0.9, 0.8);
        }

        gc.setFill(Color.web("#050506"));
        rr(gc, hl - 3.8, -hw * 0.54, 3.6, hw * 1.08, 1.4);
        gc.setStroke(Color.web("#a3a9b2", 0.85));
        gc.setLineWidth(0.5);
        gc.strokeRoundRect(hl - 3.8, -hw * 0.54, 3.6, hw * 1.08, 1.4, 1.4);
        gc.setStroke(Color.web("#79808a", 0.75));
        gc.setLineWidth(0.35);
        for (int i = 1; i <= 3; i++) gc.strokeLine(hl - 3.8 + i * 0.9, -hw * 0.54 + 0.6, hl - 3.8 + i * 0.9, hw * 0.54 - 0.6);
        for (int i = -6; i <= 6; i++) gc.strokeLine(hl - 3.5, i * 1.25, hl - 0.5, i * 1.25);

        gc.setFill(Color.web("#0b5a2f"));
        gc.fillOval(hl - 3.1, -2.7, 2.6, 5.4);
        gc.setStroke(Color.web("#dfe3e8"));
        gc.setLineWidth(0.5);
        gc.strokeOval(hl - 3.1, -2.7, 2.6, 5.4);
        wordmark(gc, "LAND ROVER", hl - 1.8, 0, -90, 0.9, 4.6, 0.24, Color.WHITE);

        wordmark(gc, "RANGE ROVER", hl - 5.9, 0, -90, 2.15, 20.5, 0.16, silver);

        for (int side = -1; side <= 1; side += 2) {
            double[] lx = {hl - 0.8, hl * 0.92, hl * 0.76, hl * 0.80};
            double[] ly = {side * hw * 0.60, side * hw * 0.72, side * hw * 0.80, side * hw * 0.68};
            gc.setFill(Color.web("#05080d"));
            gc.fillPolygon(lx, ly, 4);
            gc.setStroke(Color.web("#59606b"));
            gc.setLineWidth(0.5);
            gc.strokePolygon(lx, ly, 4);
            gc.setStroke(Color.web("#7cc7ff", 0.40));
            gc.setLineWidth(1.5);
            gc.strokeLine(hl - 1.6, side * hw * 0.64, hl * 0.82, side * hw * 0.71);
            gc.strokeLine(hl * 0.92, side * hw * 0.72, hl * 0.78, side * hw * 0.79);
            gc.setStroke(Color.web("#f2faff"));
            gc.setLineWidth(0.6);
            gc.strokeLine(hl - 1.6, side * hw * 0.64, hl * 0.82, side * hw * 0.71);
            gc.strokeLine(hl * 0.92, side * hw * 0.72, hl * 0.78, side * hw * 0.79);
            gc.setFill(Color.WHITE);
            gc.fillOval(hl - 3.0, side * hw * 0.65 - 0.5, 1.0, 1.0);
            gc.setFill(Color.web("#ffb347"));
            gc.fillRect(hl * 0.88, side * hw * 0.74 - 0.4, 0.8, 0.8);
        }

        for (int side = -1; side <= 1; side += 2) {
            double h = hw * 0.42;
            double y0 = side < 0 ? -hw * 0.72 : hw * 0.72 - h;
            gc.setFill(Color.web("#12080a", 0.85));
            rr(gc, -hl + 0.2, y0 - 0.5, 4.0, h + 1.0, 1.6);
            gc.setFill(Color.web("#ff2d3a"));
            rr(gc, -hl + 0.5, y0, 2.8, h, 1.2);
            gc.setFill(Color.web("#ffc2c6", 0.95));
            gc.fillRect(-hl + 1.2, y0 + 0.6, 0.8, h - 1.2);
        }
        gc.setFill(Color.web("#020203"));
        rr(gc, -hl + 0.2, -hw * 0.30, 3.0, hw * 0.60, 1.2);
        gc.setFill(Color.web("#ff2d3a", 0.9));
        gc.fillRect(-hl + 0.6, -hw * 0.30 + 0.4, 0.6, hw * 0.60 - 0.8);

        wordmark(gc, "RANGE ROVER", -hl * 0.84, 0, 90, 1.9, 18, 0.16, silver);

        for (int side = -1; side <= 1; side += 2) {
            double ey = side * hw * 0.46 - 1.2;
            gc.setFill(Color.web("#16171b"));
            gc.fillOval(-hl - 0.9, ey, 1.8, 2.4);
            gc.setStroke(Color.web("#b4bac2", 0.9));
            gc.setLineWidth(0.4);
            gc.strokeOval(-hl - 0.9, ey, 1.8, 2.4);
            gc.setFill(Color.web("#000000"));
            gc.fillOval(-hl - 0.5, ey + 0.55, 1.0, 1.3);
        }
    }

    private static void kart(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(Color.web("#2b2f36"));
        rr(gc, -L * 0.44, -W * 0.22, L * 0.22, W * 0.44, 4);
        gc.setFill(body(base, W));
        rr(gc, -L * 0.30, -W * 0.30, L * 0.74, W * 0.60, 10);
        rim(gc, base);
        gc.strokeRoundRect(-L * 0.30, -W * 0.30, L * 0.74, W * 0.60, 10, 10);
        gc.setStroke(Color.web("#e5e7eb")); gc.setLineWidth(3);
        gc.strokeLine(L * 0.47, -W * 0.42, L * 0.47, W * 0.42);
        gc.strokeLine(L * 0.47, -W * 0.42, L * 0.32, -W * 0.30);
        gc.strokeLine(L * 0.47, W * 0.42, L * 0.32, W * 0.30);
        gc.setFill(Color.web("#14161a"));
        rr(gc, -L * 0.22, -W * 0.20, L * 0.22, W * 0.40, 5);
        gc.setFill(Color.WHITE);
        gc.fillOval(L * 0.24, -W * 0.16, W * 0.32, W * 0.32);
        gc.setFill(Color.web("#f8fafc"));
        gc.fillOval(-L * 0.14, -W * 0.18, W * 0.36, W * 0.36);
        gc.setFill(lighten(base, -0.1));
        gc.fillRect(-L * 0.10, -1.5, W * 0.32, 3);
        gc.setStroke(Color.web("#0d0d0d")); gc.setLineWidth(2.5);
        gc.strokeLine(L * 0.13, -W * 0.20, L * 0.13, W * 0.20);
    }

    private static void police(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(body(base, W));
        rr(gc, -L / 2, -W / 2, L, W, W * 0.7);
        rim(gc, base);
        gc.strokeRoundRect(-L / 2, -W / 2, L, W, W * 0.7, W * 0.7);
        gc.setFill(Color.web("#f3f4f6"));
        rr(gc, -L * 0.30, -W / 2 + 2, L * 0.50, W - 4, 6);
        gc.setFill(glass(W));
        rr(gc, -L * 0.16, -W / 2 + 4.5, L * 0.36, W - 9, 9);
        gc.setFill(Color.web("#1b2433"));
        rr(gc, -L * 0.10, -W / 2 + 7, L * 0.20, W - 14, 5);
        gc.setFill(Color.web("#0b0f16"));
        rr(gc, -L * 0.08, -W * 0.40, 7, W * 0.80, 2);
        rr(gc, L / 2 - 3, -W / 2 + 5, 4, W - 10, 2);
        lights(gc, L, W, true);
        mirrors(gc, L, W, base);
    }

    private static void dragster(GraphicsContext gc, double L, double W, Color base) {
        double[] xs = {L / 2, L * 0.32, -L * 0.10, -L * 0.42, -L / 2, -L / 2, -L * 0.42, -L * 0.10, L * 0.32, L / 2};
        double[] ys = {-W * 0.06, -W * 0.16, -W * 0.24, -W * 0.26, -W * 0.20, W * 0.20, W * 0.26, W * 0.24, W * 0.16, W * 0.06};
        gc.setFill(Color.web("#0b0b0e"));
        rr(gc, -L * 0.42, -W / 2 - 6, L * 0.20, 15, 6); rr(gc, -L * 0.42, W / 2 - 9, L * 0.20, 15, 6);
        gc.setFill(body(base, W));
        gc.fillPolygon(xs, ys, xs.length);
        rim(gc, base);
        gc.strokePolygon(xs, ys, xs.length);
        gc.setFill(Color.web("#ffb347"));
        gc.fillPolygon(new double[]{L * 0.30, L * 0.05, L * 0.30}, new double[]{-W * 0.14, -W * 0.06, -W * 0.02}, 3);
        gc.fillPolygon(new double[]{L * 0.30, L * 0.05, L * 0.30}, new double[]{W * 0.14, W * 0.06, W * 0.02}, 3);
        gc.setFill(Color.web("#cbd5e1"));
        rr(gc, -L * 0.14, -W * 0.15, L * 0.18, W * 0.30, 3);
        gc.setFill(Color.web("#0b0b0e"));
        rr(gc, -L * 0.11, -W * 0.08, L * 0.11, W * 0.16, 2);
        gc.setFill(Color.web("#050505"));
        gc.fillOval(-L * 0.30, -W * 0.14, L * 0.12, W * 0.28);
        gc.setFill(Color.web("#fde047"));
        gc.fillOval(-L * 0.28, -W * 0.09, L * 0.07, W * 0.18);
        gc.setFill(Color.web("#14161a"));
        rr(gc, -L / 2 - 3, -W / 2 - 4, 6, W + 8, 2);
        rr(gc, L / 2 - 6, -W * 0.24, 5, W * 0.48, 2);
    }

    private static void truck(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(lighten(base, -0.22));
        rr(gc, -L / 2, -W * 0.46, L * 0.50, W * 0.92, 6);
        gc.setFill(Color.web("#1c2025"));
        rr(gc, -L / 2 + 4, -W * 0.46 + 4, L * 0.50 - 8, W * 0.92 - 8, 3);
        gc.setStroke(Color.web("#3a4048")); gc.setLineWidth(1.5);
        for (int i = 1; i < 4; i++) gc.strokeLine(-L / 2 + 4 + i * (L * 0.5 - 8) / 4, -W * 0.46 + 5, -L / 2 + 4 + i * (L * 0.5 - 8) / 4, W * 0.46 - 5);
        gc.setFill(body(base, W));
        rr(gc, L * 0.02, -W / 2, L * 0.48, W, 11);
        rim(gc, base);
        gc.strokeRoundRect(L * 0.02, -W / 2, L * 0.48, W, 11, 11);
        gc.setFill(glass(W));
        rr(gc, L * 0.31, -W / 2 + 4, L * 0.13, W - 8, 5);
        gc.setFill(body(base, W));
        rr(gc, L * 0.10, -W / 2 + 5, L * 0.19, W - 10, 4);
        gc.setFill(Color.web("#14161a"));
        gc.fillRect(L / 2 - 3, -W / 2 + 10, 3, W - 20);
        lights(gc, L, W, false);
        gc.setFill(Color.web("#ff3b30"));
        rr(gc, -L / 2, -W * 0.46 + 2, 3, 6, 2); rr(gc, -L / 2, W * 0.46 - 8, 3, 6, 2);
        mirrors(gc, L * 1.6, W, base);
    }

    private static void monster(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(body(base, W));
        rr(gc, -L * 0.34, -W * 0.30, L * 0.68, W * 0.60, 12);
        rim(gc, base);
        gc.strokeRoundRect(-L * 0.34, -W * 0.30, L * 0.68, W * 0.60, 12, 12);
        gc.setFill(glass(W));
        rr(gc, -L * 0.06, -W * 0.22, L * 0.22, W * 0.44, 6);
        gc.setFill(Color.web("#ff7a1a"));
        gc.fillPolygon(new double[]{L * 0.20, L * 0.32, L * 0.20, L * 0.25}, new double[]{-W * 0.22, -W * 0.08, 0, -W * 0.14}, 4);
        gc.fillPolygon(new double[]{L * 0.20, L * 0.32, L * 0.20, L * 0.25}, new double[]{W * 0.22, W * 0.08, 0, W * 0.14}, 4);
        gc.setStroke(Color.web("#202226")); gc.setLineWidth(2.5);
        gc.strokeLine(-L * 0.10, -W * 0.30, -L * 0.10, W * 0.30);
        gc.setFill(Color.web("#8c9096"));
        gc.fillOval(-L * 0.38, -W * 0.20, 7, 7); gc.fillOval(-L * 0.38, W * 0.20 - 7, 7, 7);
        gc.setFill(Color.web("#fff3b0"));
        rr(gc, L * 0.32, -W * 0.26, 3.5, 7, 2); rr(gc, L * 0.32, W * 0.26 - 7, 3.5, 7, 2);
    }

    private static void bike(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(lighten(base, -0.15));
        rr(gc, -L * 0.36, -W * 0.2, L * 0.30, W * 0.4, 5);
        gc.setFill(body(base, W));
        gc.fillOval(-L * 0.06, -W * 0.30, L * 0.38, W * 0.60);
        gc.setFill(Color.web("#22262c"));
        gc.fillOval(-L * 0.24, -W * 0.34, L * 0.34, W * 0.68);
        gc.setStroke(Color.web("#22262c")); gc.setLineWidth(4);
        gc.strokeLine(L * 0.02, -W * 0.28, L * 0.27, -W * 0.46);
        gc.strokeLine(L * 0.02, W * 0.28, L * 0.27, W * 0.46);
        gc.setStroke(Color.web("#0d0d0d")); gc.setLineWidth(3);
        gc.strokeLine(L * 0.28, -W * 0.54, L * 0.28, W * 0.54);
        gc.setFill(Color.WHITE);
        gc.fillOval(-L * 0.02, -W * 0.25, W * 0.5, W * 0.5);
        gc.setFill(Color.web("#e53935"));
        gc.fillRect(L * 0.0, -1.5, W * 0.46, 3);
        gc.setFill(Color.web("#fff3b0"));
        gc.fillOval(L * 0.33, -3, 5, 6);
    }

    private static void formula(GraphicsContext gc, double L, double W, Color base) {
        double[] xs = {L / 2, L * 0.20, -L * 0.10, -L * 0.40, -L / 2, -L / 2, -L * 0.40, -L * 0.10, L * 0.20, L / 2};
        double[] ys = {-W * 0.10, -W * 0.20, -W * 0.28, -W * 0.26, -W * 0.16, W * 0.16, W * 0.26, W * 0.28, W * 0.20, W * 0.10};
        gc.setFill(body(base, W));
        gc.fillPolygon(xs, ys, xs.length);
        rim(gc, base);
        gc.strokePolygon(xs, ys, xs.length);
        gc.setFill(lighten(base, -0.02));
        rr(gc, -L * 0.28, -W * 0.46, L * 0.32, W * 0.20, 5); rr(gc, -L * 0.28, W * 0.26, L * 0.32, W * 0.20, 5);
        gc.setStroke(lighten(base, 0.3)); gc.setLineWidth(1);
        gc.strokeRoundRect(-L * 0.28, -W * 0.46, L * 0.32, W * 0.20, 5, 5); gc.strokeRoundRect(-L * 0.28, W * 0.26, L * 0.32, W * 0.20, 5, 5);
        gc.setFill(Color.web("#e0302a"));
        gc.fillRect(-L * 0.45, -1.5, L * 0.9, 3);
        gc.setFill(Color.web("#e8e8ea"));
        rr(gc, L / 2 - 5, -W / 2 - 3, 6, W + 6, 2); rr(gc, -L / 2 - 2, -W / 2, 7, W, 2);
        gc.setFill(Color.web("#e0302a"));
        gc.fillRect(L / 2 - 5, -W / 2 - 3, 6, 2); gc.fillRect(L / 2 - 5, W / 2 + 1, 6, 2);
        gc.setFill(Color.web("#050505"));
        gc.fillOval(-L * 0.10, -W * 0.16, L * 0.22, W * 0.32);
        gc.setFill(Color.web("#ffd400"));
        gc.fillOval(-L * 0.04, -W * 0.11, W * 0.22, W * 0.22);
    }

    private static void buggy(GraphicsContext gc, double L, double W, Color base) {
        gc.setFill(body(base, W));
        rr(gc, -L * 0.40, -W * 0.30, L * 0.80, W * 0.60, 9);
        rim(gc, base);
        gc.strokeRoundRect(-L * 0.40, -W * 0.30, L * 0.80, W * 0.60, 9, 9);
        gc.setFill(Color.web("#1a1d21"));
        rr(gc, -L * 0.22, -W * 0.20, L * 0.22, W * 0.40, 5);
        gc.setStroke(Color.web("#2a2d33")); gc.setLineWidth(2.4);
        gc.strokeRoundRect(-L * 0.26, -W * 0.38, L * 0.42, W * 0.76, 6, 6);
        gc.strokeLine(L * 0.16, -W * 0.38, L * 0.34, -W * 0.30); gc.strokeLine(L * 0.16, W * 0.38, L * 0.34, W * 0.30);
        gc.setFill(Color.web("#15171a")); gc.fillOval(-L * 0.52, -W * 0.17, W * 0.34, W * 0.34);
        gc.setFill(Color.web("#6b7078")); gc.fillOval(-L * 0.52 + 4, -W * 0.17 + 4, W * 0.34 - 8, W * 0.34 - 8);
        gc.setFill(Color.web("#fff3b0"));
        rr(gc, L * 0.38, -W * 0.26, 3.5, 7, 2); rr(gc, L * 0.38, W * 0.26 - 7, 3.5, 7, 2);
    }
}
