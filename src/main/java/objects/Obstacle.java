package objects;

import vehicles.Vehicle;

public class Obstacle extends TrackObject {
    public enum Style {
        CONE(16), BARREL(18), TIRES(20), ROCK(22);
        private final double radius;
        Style(double radius) { this.radius = radius; }
        public double radius() { return radius; }
    }

    private final Style style;

    public Obstacle(double x, double y, Style style) {
        super(x, y, style.radius(), 0);
        this.style = style;
    }

    public Style getStyle() { return style; }

    @Override public void applyEffect(Vehicle v) { v.onCollision(this); }
    @Override public TrackObjectKind getKind() { return TrackObjectKind.OBSTACLE; }
    @Override public String getSoundName() { return "crash"; }
}
