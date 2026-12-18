package vehicles;

import objects.TrackObject;

public class RangeRover extends Vehicle {
    public RangeRover() { super(VehicleType.RANGE_ROVER, 610, 590, 2.9, "#050506", 1.12); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.78, 7.0, 0.2); }

    @Override public double getMass() { return 1.9; }
    @Override public double getOffRoadGrip() { return 0.85; }
    @Override public double getLaunchBonus() { return 1.7; }
}
