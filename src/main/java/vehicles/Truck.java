package vehicles;

import objects.TrackObject;

public class Truck extends Vehicle {
    public Truck() { super(VehicleType.TRUCK, 400, 300, 2.0, "#ff8a1f", 1.3); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.85, 5.0, 0.1); }

    @Override public double getOffRoadGrip() { return 0.55; }
}
