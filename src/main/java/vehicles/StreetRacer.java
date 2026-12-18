package vehicles;

import objects.TrackObject;

public class StreetRacer extends Vehicle {
    public StreetRacer() { super(VehicleType.STREET_RACER, 490, 400, 3.0, "#94a3b8", 1.0); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.65, 11.0, 0.4); }
}
