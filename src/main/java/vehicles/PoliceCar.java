package vehicles;

import objects.TrackObject;

public class PoliceCar extends Vehicle {
    public PoliceCar() { super(VehicleType.POLICE_CAR, 560, 500, 3.2, "#111827", 1.05); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.72, 10.0, 0.3); }

    @Override public double getOffRoadGrip() { return 0.55; }
}
