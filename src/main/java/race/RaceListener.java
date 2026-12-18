package race;

import objects.TrackObject;
import players.Player;

public interface RaceListener {
    default void onCountdown(String text) {}
    default void onRaceStart() {}
    default void onCheckpoint(Player player, int index) {}
    default void onLapCompleted(Player player, double lapTime, boolean bestLap) {}
    default void onObjectHit(Player player, TrackObject object) {}
    default void onWallHit(Player player, double impactSpeed) {}
    default void onVehicleCollision(Player a, Player b, double strength) {}
    default void onRespawn(Player player) {}
    default void onRaceFinish(RaceResult result) {}

    default void onFrame(double dt) {}
}
