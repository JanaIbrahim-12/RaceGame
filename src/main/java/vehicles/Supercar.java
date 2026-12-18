package vehicles;

import objects.TrackObject;

public class Supercar extends Vehicle {
    public Supercar() { super(VehicleType.SUPERCAR, 580, 500, 2.2, "#e22bd0", 1.1); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.55, 20.0, 0.7); }

    @Override public double getOffRoadGrip() { return 0.38; }
}
