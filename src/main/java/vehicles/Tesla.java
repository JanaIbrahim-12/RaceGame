package vehicles;

import objects.TrackObject;

public class Tesla extends Vehicle {
    public Tesla() { super(VehicleType.TESLA, 590, 610, 3.2, "#f3f5f8", 1.08); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.60, 14.0, 0.5); }

    @Override public double getMass() { return 1.35; }
    @Override public double getLaunchBonus() { return 1.6; }
}
