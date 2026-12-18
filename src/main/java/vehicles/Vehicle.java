package vehicles;

import objects.TrackObject;

public abstract class Vehicle {
    public static final double BOOST_SPEED_MULTIPLIER = 1.35;
    public static final double BASE_LENGTH = 60.0;
    public static final double BASE_WIDTH = 34.0;

    private final VehicleType type;
    private final double maxSpeed;
    private final double acceleration;
    private final double handling;
    private final String colorHex;
    private final double lengthScale;

    private double x, y;
    private double heading;
    private double speed;
    private double steering;
    private double oilTimer;
    private double boostTimer;
    private double stunTimer;
    private double collisionFlash;
    private double driftFactor;
    private double nitroCharge = 100.0;
    private boolean nitroBurnedThisTick;
    private double damage;

    protected Vehicle(VehicleType type, double maxSpeed, double acceleration, double handling,
                      String colorHex, double lengthScale) {
        if (type == null) throw new IllegalArgumentException("type is null");
        if (maxSpeed <= 0 || acceleration <= 0 || handling <= 0 || lengthScale <= 0)
            throw new IllegalArgumentException("stats must be positive");
        this.type = type;
        this.maxSpeed = maxSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.colorHex = colorHex;
        this.lengthScale = lengthScale;
    }

    public final VehicleType getType() { return type; }
    public final String getName() { return type.display(); }
    public final double getMaxSpeed() { return maxSpeed * (1.0 - damage * 0.0022); }
    public final double getAcceleration() { return acceleration * (1.0 - damage * 0.0030); }
    public final double getHandling() { return handling * (1.0 - damage * 0.0035); }
    public final String getColorHex() { return colorHex; }
    public final double getLengthScale() { return lengthScale; }
    public final double getLength() { return BASE_LENGTH * lengthScale; }

    public double getWidth() { return BASE_WIDTH; }

    public double getMass() { return lengthScale * lengthScale; }

    public double getOffRoadGrip() { return 0.45; }

    public double getLaunchBonus() { return 1.0; }

    public final double getX() { return x; }
    public final double getY() { return y; }
    public final double getHeading() { return heading; }
    public final double getSpeed() { return speed; }
    public final double getSteering() { return steering; }
    public final double getOilTimer() { return oilTimer; }
    public final double getBoostTimer() { return boostTimer; }
    public final double getStunTimer() { return stunTimer; }
    public final double getCollisionFlash() { return collisionFlash; }
    public final double getDriftFactor() { return driftFactor; }
    public final double getNitroCharge() { return nitroCharge; }
    public final double getDamage() { return damage; }
    public final boolean isDamaged() { return damage >= 1.0; }

    public final boolean useNitro(double dt) {
        if (dt <= 0 || nitroCharge <= 0) return false;
        nitroCharge = Math.max(0, nitroCharge - 42.0 * dt);
        nitroBurnedThisTick = true;
        return true;
    }

    public final void regenerateNitro(double dt) {
        if (dt > 0) nitroCharge = Math.min(100, nitroCharge + 8.0 * dt);
    }

    public final void applyDamage(double amount) {
        if (amount > 0) {
            damage = Math.min(100, damage + amount);
            triggerFlash();
        }
    }

    public final void setPosition(double x, double y) {
        if (!finite(x) || !finite(y)) throw new IllegalArgumentException("position must be finite");
        this.x = x;
        this.y = y;
    }

    public final void setHeading(double radians) {
        if (!finite(radians)) throw new IllegalArgumentException("heading must be finite");
        this.heading = normalize(radians);
    }

    public final void setSpeed(double s) {
        if (!finite(s)) throw new IllegalArgumentException("speed must be finite");
        this.speed = Math.max(-maxSpeed * 0.5, Math.min(maxSpeed * BOOST_SPEED_MULTIPLIER, s));
    }

    public final void setSteering(double s) {
        if (!finite(s)) throw new IllegalArgumentException("steering must be finite");
        this.steering = Math.max(-1.0, Math.min(1.0, s));
    }

    public final void setDriftFactor(double d) { this.driftFactor = Math.max(0, Math.min(1, d)); }

    public final double getEffectiveMaxSpeed() {
        double damagedMax = getMaxSpeed();
        return boostTimer > 0 ? damagedMax * BOOST_SPEED_MULTIPLIER : damagedMax;
    }

    public final double getSteeringControl() { return stunTimer > 0 ? 0.35 : 1.0; }

    public final void applyOilSpill(double seconds) {
        if (seconds > 0) oilTimer = Math.max(oilTimer, seconds);
    }

    public final void applyBoost(double seconds) {
        if (seconds > 0) boostTimer = Math.max(boostTimer, seconds);
    }

    public final void triggerFlash() { collisionFlash = 0.3; }

    public final void tickTimers(double dt) {
        if (oilTimer > 0) oilTimer = Math.max(0, oilTimer - dt);
        if (boostTimer > 0) boostTimer = Math.max(0, boostTimer - dt);
        if (stunTimer > 0) stunTimer = Math.max(0, stunTimer - dt);
        if (collisionFlash > 0) collisionFlash = Math.max(0, collisionFlash - dt);
        if (nitroBurnedThisTick) nitroBurnedThisTick = false;
        else regenerateNitro(dt);
    }

    public final void resetDynamicState() {
        resetForRespawn();
        nitroCharge = 100;
        nitroBurnedThisTick = false;
        damage = 0;
    }

    public final void resetForRespawn() {
        speed = 0; steering = 0; oilTimer = 0; boostTimer = 0;
        stunTimer = 0; collisionFlash = 0; driftFactor = 0;
    }

    protected final void applyCollisionPenalty(TrackObject source, double speedMultiplier,
                                               double deflectDegrees, double stunSeconds) {
        setSpeed(speed * speedMultiplier);
        applyDamage(5.0);
        double side = 1;
        if (source != null) {
            double cross = Math.cos(heading) * (source.getY() - y) - Math.sin(heading) * (source.getX() - x);
            side = cross >= 0 ? -1 : 1;
        }
        setHeading(heading + side * Math.toRadians(deflectDegrees));
        stunTimer = Math.max(stunTimer, stunSeconds);
        triggerFlash();
    }

    public abstract void onCollision(TrackObject object);

    private static boolean finite(double d) { return !Double.isNaN(d) && !Double.isInfinite(d); }

    private static double normalize(double r) {
        double t = 2 * Math.PI;
        double v = r % t;
        return v < 0 ? v + t : v;
    }
}
