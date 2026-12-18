package race;

import players.Player;
import tracks.Checkpoint;
import tracks.Gate;
import tracks.Track;
import vehicles.Vehicle;
import java.util.List;

public final class LapValidator {
    public enum Result { NONE, CHECKPOINT, LAP }

    private static final double TOUCH_RADIUS = 14;

    private LapValidator() {}

    public static Result update(Player player, Track track, double raceTimeSeconds) {
        if (player.hasFinished()) return Result.NONE;
        Vehicle v = player.getVehicle();
        double fromX = player.getPreviousX(), fromY = player.getPreviousY();
        double toX = v.getX(), toY = v.getY();
        Result result = Result.NONE;

        List<Checkpoint> checkpoints = track.getCheckpoints();
        if (player.getNextCheckpoint() < checkpoints.size()) {
            Gate gate = checkpoints.get(player.getNextCheckpoint()).getGate();
            if (gate.crossedForward(fromX, fromY, toX, toY, TOUCH_RADIUS)) {
                player.markCheckpointPassed();
                if (player.getNextCheckpoint() == checkpoints.size()) player.armFinish();
                result = Result.CHECKPOINT;
            }
        } else if (player.isFinishArmed()) {
            Gate finish = track.getFinishLine();
            if (finish.crossedForward(fromX, fromY, toX, toY, TOUCH_RADIUS)) {
                result = player.completeLap(raceTimeSeconds) ? Result.LAP : Result.NONE;
            }
        }
        player.syncCrossingHistory();
        return result;
    }
}
