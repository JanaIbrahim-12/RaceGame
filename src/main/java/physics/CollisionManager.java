package physics;

import players.Player;
import objects.TrackObject;
import tracks.Track;
import vehicles.Vehicle;
import java.util.List;

public final class CollisionManager {
    public interface Events {
        void objectHit(Player player, TrackObject object);
        void carCollision(Player a, Player b, double strength);
    }

    private static final double RESTITUTION = 0.35;
    private static final double CAR_HIT_COOLDOWN = 0.3;

    private double[][] cooldown = new double[0][0];
    private boolean[][] inContact = new boolean[0][0];
    private List<TrackObject> trackedObjects;
    private double carCooldown;
    private final double[] circlesA = new double[Hitbox.CIRCLES * 3];
    private final double[] circlesB = new double[Hitbox.CIRCLES * 3];

    public void reset(int players, int objects) {
        cooldown = new double[players][objects];
        inContact = new boolean[players][objects];
        trackedObjects = null;
        carCooldown = 0;
    }

    public void update(List<Player> players, Track track, double dt, Events events) {
        List<TrackObject> objects = track.getObjects();
        if (objects != trackedObjects || cooldown.length != players.size()
                || (cooldown.length > 0 && cooldown[0].length != objects.size())) {
            reset(players.size(), objects.size());
            trackedObjects = objects;
        }
        carCooldown = Math.max(0, carCooldown - dt);

        for (int pi = 0; pi < players.size(); pi++) {
            Player player = players.get(pi);
            Vehicle v = player.getVehicle();
            Hitbox.fill(v, circlesA);
            for (int oi = 0; oi < objects.size(); oi++) {
                if (cooldown[pi][oi] > 0) cooldown[pi][oi] = Math.max(0, cooldown[pi][oi] - dt);
                TrackObject obj = objects.get(oi);
                boolean touching = touches(circlesA, obj.getX(), obj.getY(), obj.getRadius());
                boolean began = touching && !inContact[pi][oi];
                inContact[pi][oi] = touching;
                if (began && cooldown[pi][oi] <= 0) {
                    obj.applyEffect(v);
                    cooldown[pi][oi] = obj.getCooldown();
                    events.objectHit(player, obj);
                }
            }
        }
        if (players.size() == 2) vehicleVsVehicle(players.get(0), players.get(1), events);
    }

    private static boolean touches(double[] circles, double ox, double oy, double or) {
        for (int i = 0; i < Hitbox.CIRCLES; i++) {
            double dx = circles[i * 3] - ox, dy = circles[i * 3 + 1] - oy, r = circles[i * 3 + 2] + or;
            if (dx * dx + dy * dy <= r * r) return true;
        }
        return false;
    }

    private void vehicleVsVehicle(Player pa, Player pb, Events events) {
        Vehicle a = pa.getVehicle(), b = pb.getVehicle();
        Hitbox.fill(a, circlesA);
        Hitbox.fill(b, circlesB);

        double bestPen = 0, nx = 0, ny = 0;
        for (int i = 0; i < Hitbox.CIRCLES; i++) {
            for (int j = 0; j < Hitbox.CIRCLES; j++) {
                double dx = circlesB[j * 3] - circlesA[i * 3], dy = circlesB[j * 3 + 1] - circlesA[i * 3 + 1];
                double dist = Math.hypot(dx, dy);
                double pen = circlesA[i * 3 + 2] + circlesB[j * 3 + 2] - dist;
                if (pen > bestPen) {
                    bestPen = pen;
                    if (dist > 1e-6) { nx = dx / dist; ny = dy / dist; }
                    else { nx = Math.cos(a.getHeading() + Math.PI / 2); ny = Math.sin(a.getHeading() + Math.PI / 2); }
                }
            }
        }
        if (bestPen <= 0) return;

        double ma = a.getMass(), mb = b.getMass(), total = ma + mb;
        a.setPosition(a.getX() - nx * bestPen * mb / total, a.getY() - ny * bestPen * mb / total);
        b.setPosition(b.getX() + nx * bestPen * ma / total, b.getY() + ny * bestPen * ma / total);

        double avx = Math.cos(a.getHeading()) * a.getSpeed(), avy = Math.sin(a.getHeading()) * a.getSpeed();
        double bvx = Math.cos(b.getHeading()) * b.getSpeed(), bvy = Math.sin(b.getHeading()) * b.getSpeed();
        double closing = (avx - bvx) * nx + (avy - bvy) * ny;
        if (closing <= 0) return;
        if (closing > 35) {
            double damage = Math.min(10, (closing - 35) * 0.055);
            a.applyDamage(damage);
            b.applyDamage(damage);
        }

        double j = (1 + RESTITUTION) * closing / (1 / ma + 1 / mb);
        avx -= j / ma * nx; avy -= j / ma * ny;
        bvx += j / mb * nx; bvy += j / mb * ny;
        steerTowards(a, avx, avy);
        steerTowards(b, bvx, bvy);

        if (carCooldown <= 0 && closing > 40) {
            carCooldown = CAR_HIT_COOLDOWN;
            a.triggerFlash();
            b.triggerFlash();
            events.carCollision(pa, pb, closing);
        }
    }

    private static void steerTowards(Vehicle v, double vx, double vy) {
        double mag = Math.hypot(vx, vy);
        if (mag < 1) { v.setSpeed(0); return; }
        double forward = vx * Math.cos(v.getHeading()) + vy * Math.sin(v.getHeading());
        double dir = Math.atan2(vy, vx) + (forward >= 0 ? 0 : Math.PI);
        double diff = dir - v.getHeading();
        while (diff > Math.PI) diff -= 2 * Math.PI;
        while (diff < -Math.PI) diff += 2 * Math.PI;
        v.setHeading(v.getHeading() + diff * 0.5);
        v.setSpeed(forward >= 0 ? mag : -mag);
    }
}
