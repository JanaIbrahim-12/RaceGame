package vehicles;

import objects.TrackObject;

public class Bike extends Vehicle {
    public Bike() { super(VehicleType.BIKE, 430, 320, 3.4, "#22cc66", 0.8); }

    @Override public void onCollision(TrackObject o) { applyCollisionPenalty(o, 0.35, 25.0, 0.5); }

    @Override public double getWidth() { return 20; }
    @Override public double getMass() { return 0.6; }
}
