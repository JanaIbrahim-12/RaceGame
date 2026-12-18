package tracks;

public final class Gate {
    private final double x, y, angle, width, depth;
    private final double cos, sin;

    public Gate(double x, double y, double angle, double width, double depth) {
        if (width <= 0 || depth <= 0) throw new IllegalArgumentException("size must be > 0");
        this.x = x; this.y = y; this.angle = angle; this.width = width; this.depth = depth;
        this.cos = Math.cos(angle); this.sin = Math.sin(angle);
    }

    public double getX() { return x; }
    public double getY() { return y; }

    public double getAngle() { return angle; }

    public double getWidth() { return width; }

    public double getDepth() { return depth; }

    public boolean touches(double px, double py, double radius) {
        double dx = px - x, dy = py - y;
        double along = dx * cos + dy * sin;
        double across = -dx * sin + dy * cos;
        return Math.abs(along) <= depth / 2 + radius && Math.abs(across) <= width / 2 + radius;
    }

    public boolean isForward(double vx, double vy) { return vx * cos + vy * sin > 0; }

    public boolean crossedForward(double fromX, double fromY, double toX, double toY, double lateralTolerance) {
        double before = (fromX - x) * cos + (fromY - y) * sin;
        double after = (toX - x) * cos + (toY - y) * sin;
        if (before > 0 || after <= 0) return false;
        double t = before / (before - after);
        double hitX = fromX + (toX - fromX) * t;
        double hitY = fromY + (toY - fromY) * t;
        double across = -(hitX - x) * sin + (hitY - y) * cos;
        return Math.abs(across) <= width / 2 + lateralTolerance;
    }
}
