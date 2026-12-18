package objects;

import vehicles.Vehicle;

public class OilSpill extends TrackObject {
    public static final double DURATION = 1.2;

    public OilSpill(double x, double y) { super(x, y, 30, 0); }

    @Override public void applyEffect(Vehicle v) { v.applyOilSpill(DURATION); }
    @Override public TrackObjectKind getKind() { return TrackObjectKind.OIL; }
    @Override public double getCooldown() { return 2.0; }
    @Override public String getSoundName() { return "oil"; }
}
