package players;

import tracks.StartPosition;
import tracks.Surface;
import tracks.Track;
import vehicles.Vehicle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Player {
    private final int index;
    private final PlayerInput input;
    private final Vehicle vehicle;
    private final int requiredLaps;
    private String name;

    private int completedLaps;
    private int nextCheckpoint;
    private boolean finishArmed;
    private double finishTime = -1;
    private double lapStart;
    private final List<Double> lapTimes = new ArrayList<>();
    private double progress;
    private double previousX, previousY;

    private Surface surface = Surface.ROAD;
    private boolean braking;
    private boolean throttle;
    private boolean handbraking;
    private boolean nitroActive;

    public Player(int index, String name, PlayerInput input, Vehicle vehicle, int requiredLaps, Track track) {
        if (requiredLaps < 1) throw new IllegalArgumentException("requiredLaps must be >= 1");
        this.index = index;
        this.input = input;
        this.vehicle = vehicle;
        this.requiredLaps = requiredLaps;
        this.name = (name == null || name.isBlank()) ? "Player " + (index + 1) : name.trim();
        placeAt(track.getStart(index), true);
    }

    public void respawn(Track track) {
        placeAt(track.respawnPosition(nextCheckpoint, index), false);
    }

    private void placeAt(StartPosition p, boolean freshRace) {
        if (freshRace) vehicle.resetDynamicState(); else vehicle.resetForRespawn();
        vehicle.setPosition(p.getX(), p.getY());
        vehicle.setHeading(p.getHeadingRad());
        syncCrossingHistory();
    }

    public int getIndex() { return index; }
    public String getName() { return name; }
    public PlayerInput getInput() { return input; }
    public Vehicle getVehicle() { return vehicle; }
    public int getCompletedLaps() { return completedLaps; }
    public int getNextCheckpoint() { return nextCheckpoint; }
    public int getRequiredLaps() { return requiredLaps; }
    public double getFinishTime() { return finishTime; }
    public boolean hasFinished() { return finishTime >= 0; }
    public boolean isFinishArmed() { return finishArmed; }
    public List<Double> getLapTimes() { return Collections.unmodifiableList(lapTimes); }
    public double getBestLap() { return lapTimes.stream().mapToDouble(Double::doubleValue).min().orElse(-1); }
    public double getProgress() { return progress; }
    public void setProgress(double progress) { this.progress = progress; }
    public double getPreviousX() { return previousX; }
    public double getPreviousY() { return previousY; }

    public void syncCrossingHistory() {
        previousX = vehicle.getX();
        previousY = vehicle.getY();
    }
    public Surface getSurface() { return surface; }
    public void setSurface(Surface surface) { this.surface = surface; }
    public boolean isBraking() { return braking; }
    public void setBraking(boolean braking) { this.braking = braking; }
    public boolean isThrottle() { return throttle; }
    public void setThrottle(boolean throttle) { this.throttle = throttle; }
    public boolean isHandbraking() { return handbraking; }
    public void setHandbraking(boolean handbraking) { this.handbraking = handbraking; }
    public boolean isNitroActive() { return nitroActive; }
    public void setNitroActive(boolean nitroActive) { this.nitroActive = nitroActive; }

    public void markCheckpointPassed() { nextCheckpoint++; }
    public void armFinish() { finishArmed = true; }

    public boolean completeLap(double raceTimeSeconds) {
        if (!finishArmed) return false;
        completedLaps++;
        nextCheckpoint = 0;
        finishArmed = false;
        lapTimes.add(raceTimeSeconds - lapStart);
        lapStart = raceTimeSeconds;
        if (completedLaps >= requiredLaps) finishTime = raceTimeSeconds;
        return true;
    }
}
