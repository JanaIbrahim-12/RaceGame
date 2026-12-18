package vehicles;

import objects.TrackObject;

public class FormulaCar extends Vehicle {
    public FormulaCar() { super(VehicleType.FORMULA_CAR, 600, 470, 3.3, "#0a0a0a", 1.2); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.40, 22.0, 0.6); }

    @Override public double getOffRoadGrip() { return 0.30; }
    @Override public double getMass() { return 0.85; }
}
