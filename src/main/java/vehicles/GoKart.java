package vehicles;

import objects.TrackObject;

public class GoKart extends Vehicle {
    public GoKart() { super(VehicleType.GO_KART, 440, 520, 4.2, "#14b8a6", 0.72); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.5, 20.0, 0.5); }

    @Override public double getWidth() { return 26; }
    @Override public double getMass() { return 0.45; }
    @Override public double getOffRoadGrip() { return 0.42; }
}
