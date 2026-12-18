package vehicles;

import objects.TrackObject;

public class SportsCar extends Vehicle {
    public SportsCar() { super(VehicleType.SPORTS_CAR, 600, 550, 3.5, "#2f6bff", 1.0); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.65, 18.0, 0.9); }
}
