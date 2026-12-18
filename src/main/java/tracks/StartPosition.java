package tracks;

public class StartPosition {
    private final double x, y, headingRad;

    public StartPosition(double x, double y, double headingRad) {
        this.x = x; this.y = y; this.headingRad = headingRad;
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getHeadingRad() { return headingRad; }
}
