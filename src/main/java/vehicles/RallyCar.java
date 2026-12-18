package vehicles;

import objects.TrackObject;

public class RallyCar extends Vehicle {
    public RallyCar() { super(VehicleType.RALLY_CAR, 470, 380, 3.1, "#f5c542", 1.0); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.72, 8.0, 0.25); }

    @Override public double getOffRoadGrip() { return 0.75; }
}
