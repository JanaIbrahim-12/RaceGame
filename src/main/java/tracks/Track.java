package tracks;

import app.GameConfig;
import objects.TrackObject;
import java.util.List;

public final class Track {
    private final TrackTheme theme;
    private final TrackGeometry geometry;
    private final List<Checkpoint> checkpoints;
    private final Gate finishLine;
    private final List<TrackObject> objects;
    private final StartPosition[] starts;
    private final double roadHalfWidth = GameConfig.ROAD_HALF_WIDTH;
    private final double shoulder = GameConfig.SHOULDER_WIDTH;

    public Track(TrackTheme theme, TrackGeometry geometry, List<Checkpoint> checkpoints, Gate finishLine,
                 List<TrackObject> objects, StartPosition[] starts) {
        if (checkpoints.size() < 4 || checkpoints.size() > 6)
            throw new IllegalArgumentException("Track must have 4-6 checkpoints");
        if (starts.length != 2) throw new IllegalArgumentException("Needs 2 start positions");
        for (int i = 0; i < checkpoints.size(); i++)
            if (checkpoints.get(i).getIndex() != i)
                throw new IllegalArgumentException("Checkpoints must be ordered 0..n");
        this.theme = theme;
        this.geometry = geometry;
        this.checkpoints = List.copyOf(checkpoints);
        this.finishLine = finishLine;
        this.objects = List.copyOf(objects);
        this.starts = starts.clone();
    }

    public TrackTheme getTheme() { return theme; }
    public TrackGeometry getGeometry() { return geometry; }
    public List<Checkpoint> getCheckpoints() { return checkpoints; }
    public Gate getFinishLine() { return finishLine; }
    public List<TrackObject> getObjects() { return objects; }
    public StartPosition getStart(int playerIndex) { return starts[playerIndex]; }
    public double getLength() { return geometry.length(); }
    public double getRoadHalfWidth() { return roadHalfWidth; }
    public double getShoulderWidth() { return shoulder; }

    public double getWallDistance() { return roadHalfWidth + shoulder; }
    public double getWorldWidth() { return GameConfig.WORLD_WIDTH; }
    public double getWorldHeight() { return GameConfig.WORLD_HEIGHT; }

    public TrackProbe probe(double x, double y) { return geometry.probe(x, y); }

    public Surface surfaceOf(TrackProbe p) {
        if (p.dist() <= roadHalfWidth) return Surface.ROAD;
        if (p.dist() > getWallDistance()) return Surface.WALL;
        return switch (theme) {
            case DESERT_SPEEDWAY -> Surface.SAND;
            case SNOW_MOUNTAIN -> Surface.SNOW;
            case INDUSTRIAL_CIRCUIT, NEON_CITY, MAGMA_RUN -> Surface.CONCRETE;
            case CORAL_BAY -> Surface.SAND;
            case GREEN_VALLEY, REDWOOD_PASS -> Surface.GRASS;
        };
    }

    public Surface surfaceAt(double x, double y) { return surfaceOf(probe(x, y)); }

    public StartPosition respawnPosition(int passedCheckpoints, int playerIndex) {
        if (passedCheckpoints <= 0) return starts[playerIndex];
        Gate g = checkpoints.get(Math.min(passedCheckpoints, checkpoints.size()) - 1).getGate();
        double side = playerIndex == 0 ? -1 : 1;
        double nx = -Math.sin(g.getAngle()), ny = Math.cos(g.getAngle());
        return new StartPosition(g.getX() + nx * 22 * side, g.getY() + ny * 22 * side, g.getAngle());
    }
}
