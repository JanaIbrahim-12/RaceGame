package vehicles;

import objects.TrackObject;

public class MuscleCar extends Vehicle {
    public MuscleCar() { super(VehicleType.MUSCLE_CAR, 500, 520, 2.4, "#d62828", 1.1); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.62, 14.0, 0.5); }

    @Override public double getLaunchBonus() { return 1.3; }
}
