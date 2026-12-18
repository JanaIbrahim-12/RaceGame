package vehicles;

import objects.TrackObject;

public class MonsterTruck extends Vehicle {
    public MonsterTruck() { super(VehicleType.MONSTER_TRUCK, 360, 240, 2.0, "#7c3aed", 1.4); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.90, 3.0, 0.05); }

    @Override public double getWidth() { return 40; }
    @Override public double getOffRoadGrip() { return 0.65; }
}
