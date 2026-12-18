package objects;

import vehicles.Vehicle;

public abstract class TrackObject {
    private final double x, y, radius, angle;

    protected TrackObject(double x, double y, double radius, double angle) {
        if (!(radius > 0)) throw new IllegalArgumentException("radius must be > 0");
        this.x = x; this.y = y; this.radius = radius; this.angle = angle;
    }

    public final double getX() { return x; }
    public final double getY() { return y; }
    public final double getRadius() { return radius; }

    public final double getAngle() { return angle; }

    public abstract void applyEffect(Vehicle vehicle);

    public abstract TrackObjectKind getKind();

    public double getCooldown() { return 1.0; }

    public String getSoundName() { return ""; }
}
