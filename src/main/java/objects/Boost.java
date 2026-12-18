package objects;

import vehicles.Vehicle;

public class Boost extends TrackObject {
    public static final double DURATION = 2.0;

    public Boost(double x, double y, double angle) { super(x, y, 26, angle); }

    @Override public void applyEffect(Vehicle v) { v.applyBoost(DURATION); }
    @Override public TrackObjectKind getKind() { return TrackObjectKind.BOOST; }
    @Override public double getCooldown() { return 1.5; }
    @Override public String getSoundName() { return "boost"; }
}
