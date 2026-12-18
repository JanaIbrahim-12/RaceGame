package physics;

import app.GameConfig;
import players.InputManager;
import players.Player;
import players.PlayerInput;
import tracks.Surface;
import tracks.Track;
import tracks.TrackProbe;
import vehicles.Vehicle;

public final class PhysicsEngine {
    private static final double BRAKE_DECEL = 700;
    private static final double REVERSE_ACCEL_FACTOR = 0.6;
    private static final double REVERSE_LIMIT = 0.35;
    private static final double COAST_DRAG = 0.9;
    private static final double ROLLING = 25;
    private static final double BOOST_ACCEL = 2.2;
    private static final double OVERSPEED_DECAY = 2.5;
    private static final double GRASS_DECAY = 4.0;
    private static final double GRASS_DRAG = 0.8;
    private static final double HANDBRAKE_DECEL = 520;
    private static final double OIL_GRIP = 0.35;
    private static final double STEER_RESPONSE = 9.0;
    private static final double TURN_GAIN = 0.7;
    private static final double LOW_SPEED_FULL_STEER = 70;
    private static final double HIGH_SPEED_UNDERSTEER = 0.35;
    private static final double WALL_MARGIN = 12;
    private static final double WALL_RESTITUTION = 0.25;
    private static final double WALL_FRICTION = 0.82;

    public double step(Player player, InputManager input, boolean inputEnabled, Track track, double dt) {
        Vehicle v = player.getVehicle();
        PlayerInput keys = player.getInput();
        boolean live = inputEnabled && !player.hasFinished();
        boolean accel = live && input.accelerating(keys);
        boolean brake = live && input.braking(keys);
        boolean left = live && input.left(keys);
        boolean right = live && input.right(keys);
        boolean handbrake = live && input.handbraking(keys);
        boolean nitro = live && input.nitro(keys) && v.getSpeed() > 35 && v.useNitro(dt);
        player.setNitroActive(nitro);
        player.setHandbraking(handbrake);

        boolean oiled = v.getOilTimer() > 0;
        boolean boosting = v.getBoostTimer() > 0;
        double maxSpeed = v.getMaxSpeed() * GameConfig.SPEED_SCALE;
        double topSpeed = v.getEffectiveMaxSpeed() * GameConfig.SPEED_SCALE * (nitro ? 1.22 : 1.0);
        Surface surface = track.surfaceAt(v.getX(), v.getY());
        player.setSurface(surface);
        double surfaceGrip = switch (surface) {
            case ROAD -> 1.0;
            case GRASS -> 0.72;
            case SAND -> 0.58;
            case SNOW -> 0.48;
            case CONCRETE -> 0.82;
            case WALL -> 0.35;
        };
        double surfaceDrag = switch (surface) {
            case ROAD -> 0.0;
            case GRASS -> 0.8;
            case SAND -> 1.35;
            case SNOW -> 0.42;
            case CONCRETE -> 0.28;
            case WALL -> 1.6;
        };
        double grip = (oiled ? OIL_GRIP : 1.0) * surfaceGrip;
        boolean offRoad = surface != Surface.ROAD;

        double previous = v.getSpeed();
        double speed = previous;
        if (accel) {
            if (speed < -5) {
                speed += BRAKE_DECEL * grip * dt;
            } else {
                double ratio = Math.min(1.0, Math.max(0, speed) / topSpeed);
                double launch = 1.0 + (v.getLaunchBonus() - 1.0) * Math.max(0, 1 - speed / (0.45 * maxSpeed));
                double a = v.getAcceleration() * GameConfig.SPEED_SCALE * launch * (1 - ratio * ratio)
                        * (boosting ? BOOST_ACCEL : 1.0) * (nitro ? 1.45 : 1.0)
                        * (oiled ? 0.5 : 1.0) * surfaceGrip;
                speed += a * dt;
            }
        } else if (brake) {
            if (speed > 5) speed -= BRAKE_DECEL * grip * dt;
            else speed -= v.getAcceleration() * GameConfig.SPEED_SCALE * REVERSE_ACCEL_FACTOR * dt;
        } else if (handbrake) {
            speed -= Math.signum(speed) * HANDBRAKE_DECEL * dt;
            if (Math.abs(speed) < 12) speed = 0;
        } else {
            speed -= speed * COAST_DRAG * dt;
            speed -= Math.signum(speed) * ROLLING * dt;
            if (previous * speed < 0) speed = 0;
        }
        if (brake && previous > 5 && speed < 0) speed = 0;
        speed = Math.max(speed, -maxSpeed * REVERSE_LIMIT);

        double limit = offRoad ? maxSpeed * v.getOffRoadGrip() * (0.85 + surfaceGrip * 0.15) : topSpeed;
        if (speed > limit) speed -= (speed - limit) * (1 - Math.exp(-(offRoad ? GRASS_DECAY : OVERSPEED_DECAY) * dt));
        if (offRoad) speed *= Math.exp(-(GRASS_DRAG + surfaceDrag) * dt);
        if (player.hasFinished()) speed *= Math.exp(-2.5 * dt);
        v.setSpeed(speed);
        speed = v.getSpeed();

        double target = (oiled || !live) ? 0 : (right ? 1 : 0) - (left ? 1 : 0);
        double steer = v.getSteering();
        steer += (target - steer) * Math.min(1.0, STEER_RESPONSE * dt);
        v.setSteering(steer);

        double abs = Math.abs(speed);
        double lowSpeed = Math.max(0.25, Math.min(1.0, abs / LOW_SPEED_FULL_STEER));
        double highSpeed = 1 - HIGH_SPEED_UNDERSTEER * Math.min(1.3, abs / maxSpeed);
        if (handbrake) highSpeed *= 1.22;
        double turnRate = v.getHandling() * TURN_GAIN * lowSpeed * highSpeed * v.getSteeringControl() * (offRoad ? surfaceGrip : 1.0);

        if (!oiled) v.setHeading(v.getHeading() + steer * turnRate * (speed < 0 ? -1 : 1) * dt);

        double wantDrift = 0;
        if (handbrake && abs > 35) wantDrift = Math.min(1, 0.45 + abs / Math.max(1, maxSpeed) * 0.45);
        else if (oiled && abs > 50) wantDrift = 1;
        else if (Math.abs(steer) > 0.55 && speed > 0.6 * maxSpeed) wantDrift = Math.min(1, (speed / maxSpeed - 0.5) * 3);
        double drift = v.getDriftFactor();
        drift += Math.signum(wantDrift - drift) * Math.min(Math.abs(wantDrift - drift), (wantDrift > drift ? 4 : 2.5) * dt);
        v.setDriftFactor(drift);

        player.setThrottle(accel);
        player.setBraking((brake || handbrake) && speed > 20);

        double nx = v.getX() + Math.cos(v.getHeading()) * speed * dt;
        double ny = v.getY() + Math.sin(v.getHeading()) * speed * dt;
        double impact = 0;

        TrackProbe p = track.probe(nx, ny);
        double wall = track.getWallDistance() - WALL_MARGIN;
        if (p.dist() > wall && p.dist() > 0) {
            double inX = (p.cx() - nx) / p.dist(), inY = (p.cy() - ny) / p.dist();
            nx = p.cx() - inX * wall;
            ny = p.cy() - inY * wall;
            double vx = Math.cos(v.getHeading()) * speed, vy = Math.sin(v.getHeading()) * speed;
            double vn = vx * inX + vy * inY;
            if (vn < 0) {
                impact = -vn;
                if (impact > 65) v.applyDamage(Math.min(12, (impact - 55) * 0.12));
                vx -= (1 + WALL_RESTITUTION) * vn * inX;
                vy -= (1 + WALL_RESTITUTION) * vn * inY;
                double mag = Math.hypot(vx, vy) * WALL_FRICTION;
                if (mag > 1) {
                    v.setHeading(Math.atan2(speed >= 0 ? vy : -vy, speed >= 0 ? vx : -vx));
                    v.setSpeed(speed >= 0 ? mag : -mag);
                } else {
                    v.setSpeed(0);
                }
            }
        }
        nx = Math.max(8, Math.min(track.getWorldWidth() - 8, nx));
        ny = Math.max(8, Math.min(track.getWorldHeight() - 8, ny));
        v.setPosition(nx, ny);
        v.tickTimers(dt);
        return impact;
    }
}
