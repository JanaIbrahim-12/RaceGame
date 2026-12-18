package vehicles;

import objects.TrackObject;

public class Buggy extends Vehicle {
    public Buggy() { super(VehicleType.BUGGY, 440, 340, 3.6, "#84cc16", 0.9); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.74, 9.0, 0.25); }

    @Override public double getOffRoadGrip() { return 0.78; }
}
