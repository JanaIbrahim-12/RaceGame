package vehicles;

import objects.TrackObject;

public class Dragster extends Vehicle {
    public Dragster() { super(VehicleType.DRAGSTER, 680, 620, 1.8, "#15803d", 1.5); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.45, 26.0, 0.9); }

    @Override public double getWidth() { return 24; }
    @Override public double getMass() { return 1.2; }
    @Override public double getLaunchBonus() { return 1.4; }
    @Override public double getOffRoadGrip() { return 0.28; }
}
