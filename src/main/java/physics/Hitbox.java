package physics;

import vehicles.Vehicle;

public final class Hitbox {
    public static final int CIRCLES = 3;

    private Hitbox() {}

    public static double radius(Vehicle v) { return v.getWidth() / 2 - 1; }

    public static void fill(Vehicle v, double[] out) {
        double r = radius(v);
        double d = Math.max(0, v.getLength() / 2 - r - 1);
        double cos = Math.cos(v.getHeading()), sin = Math.sin(v.getHeading());
        for (int i = 0; i < CIRCLES; i++) {
            double off = (i - 1) * d;
            out[i * 3] = v.getX() + cos * off;
            out[i * 3 + 1] = v.getY() + sin * off;
            out[i * 3 + 2] = r;
        }
    }
}
