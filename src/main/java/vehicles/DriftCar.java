package vehicles;

import objects.TrackObject;

public class DriftCar extends Vehicle {
    public DriftCar() { super(VehicleType.DRIFT_CAR, 480, 360, 3.8, "#a855f7", 1.0); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.70, 12.0, 0.4); }
}
