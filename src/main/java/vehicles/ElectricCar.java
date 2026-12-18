package vehicles;

import objects.TrackObject;

public class ElectricCar extends Vehicle {
    public ElectricCar() { super(VehicleType.ELECTRIC_CAR, 500, 560, 2.7, "#22d3ee", 1.0); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.60, 12.0, 0.4); }

    @Override public double getLaunchBonus() { return 1.5; }
}
