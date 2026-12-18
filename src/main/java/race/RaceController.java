package race;

import app.GameConfig;
import javafx.animation.AnimationTimer;
import objects.TrackObject;
import physics.CollisionManager;
import physics.PhysicsEngine;
import players.InputManager;
import players.Player;
import players.PlayerInput;
import tracks.Track;
import tracks.TrackProbe;
import vehicles.VehicleFactory;
import vehicles.VehicleType;
import java.util.ArrayList;
import java.util.List;

public class RaceController {
    public enum Phase { COUNTDOWN, RACING, FINISHED }

    private final Track track;
    private final List<Player> players;
    private final InputManager input = new InputManager();
    private final RaceTimer timer = new RaceTimer();
    private final PhysicsEngine physics = new PhysicsEngine();
    private final CollisionManager collisions = new CollisionManager();
    private final RaceListener listener;

    private Phase phase = Phase.COUNTDOWN;
    private double countdown = GameConfig.COUNTDOWN_SECONDS;
    private int lastCountdownNumber = Integer.MAX_VALUE;
    private double accumulator;
    private boolean paused;
    private RaceResult result;
    private AnimationTimer loop;

    private final CollisionManager.Events collisionEvents = new CollisionManager.Events() {
        @Override public void objectHit(Player p, TrackObject o) { listener.onObjectHit(p, o); }
        @Override public void carCollision(Player a, Player b, double strength) { listener.onVehicleCollision(a, b, strength); }
    };

    public RaceController(Track track, String name1, VehicleType type1, String name2, VehicleType type2,
                          int lapCount, RaceListener listener) {
        this.track = track;
        this.listener = listener;
        Player p1 = new Player(0, name1, PlayerInput.P1, VehicleFactory.create(type1), lapCount, track);
        Player p2 = new Player(1, name2, PlayerInput.P2, VehicleFactory.create(type2), lapCount, track);
        this.players = List.of(p1, p2);
        collisions.reset(2, track.getObjects().size());
        updateProgress();
    }

    public void start() {
        if (loop != null) return;
        loop = new AnimationTimer() {
            private long last;
            @Override public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = Math.min(0.1, (now - last) / 1_000_000_000.0);
                last = now;
                advance(paused ? 0 : dt);
                listener.onFrame(paused ? 0 : dt);
            }
        };
        loop.start();
    }

    public void stop() {
        if (loop != null) { loop.stop(); loop = null; }
        input.clear();
    }

    public void pause() { if (phase != Phase.FINISHED) { paused = true; input.clear(); } }
    public void resume() { paused = false; }
    public boolean isPaused() { return paused; }

    public void advance(double dt) {
        if (phase == Phase.FINISHED) {
            freeze();
            return;
        }
        accumulator += dt;
        while (phase != Phase.FINISHED && accumulator >= GameConfig.PHYSICS_STEP) {
            step(GameConfig.PHYSICS_STEP);
            accumulator -= GameConfig.PHYSICS_STEP;
        }
        if (phase == Phase.FINISHED) freeze();
    }

    private void freeze() {
        accumulator = 0;
        input.clear();
    }

    public InputManager getInput() { return input; }
    public List<Player> getPlayers() { return players; }
    public Track getTrack() { return track; }
    public RaceTimer getTimer() { return timer; }
    public Phase getPhase() { return phase; }
    public RaceResult getResult() { return result; }

    public int getPosition(Player p) {
        if (result != null) return result.getPlace(p);
        return lead(p, players.get(1 - p.getIndex())) >= 0 ? 1 : 2;
    }

    private static int lead(Player p, Player other) {
        if (p.hasFinished() != other.hasFinished()) return p.hasFinished() ? 1 : -1;
        if (p.hasFinished()) {
            double gap = other.getFinishTime() - p.getFinishTime();
            if (Math.abs(gap) <= RaceResult.TIE_TOLERANCE) return 0;
            return gap > 0 ? 1 : -1;
        }
        int comparison = Double.compare(p.getProgress(), other.getProgress());
        if (comparison == 0) comparison = Integer.compare(p.getNextCheckpoint(), other.getNextCheckpoint());
        if (comparison == 0) comparison = Integer.compare(p.getCompletedLaps(), other.getCompletedLaps());
        return comparison;
    }

    private static int order(Player a, Player b) {
        int lead = lead(a, b);
        return lead != 0 ? -lead : Integer.compare(a.getIndex(), b.getIndex());
    }

    private void step(double dt) {
        switch (phase) {
            case COUNTDOWN -> {
                countdown -= dt;
                int number = (int) Math.ceil(countdown);
                if (countdown > 0 && number != lastCountdownNumber) {
                    lastCountdownNumber = number;
                    listener.onCountdown(String.valueOf(number));
                }
                for (Player p : players) physics.step(p, input, false, track, dt);
                if (countdown <= 0) {
                    phase = Phase.RACING;
                    for (Player p : players) p.syncCrossingHistory();
                    input.clearTaps();
                    timer.start();
                    listener.onCountdown("GO!");
                    listener.onRaceStart();
                }
            }
            case RACING -> {
                timer.tick(dt);
                for (Player p : players) {
                    if (input.consumeTap(p.getInput().respawn()) && !p.hasFinished()) {
                        p.respawn(track);
                        listener.onRespawn(p);
                    }
                    double impact = physics.step(p, input, true, track, dt);
                    if (impact > 25) listener.onWallHit(p, impact);
                }
                collisions.update(players, track, dt, collisionEvents);
                for (Player p : players) {
                    LapValidator.Result r = LapValidator.update(p, track, timer.getElapsed());
                    if (r == LapValidator.Result.CHECKPOINT) {
                        listener.onCheckpoint(p, p.getNextCheckpoint() - 1);
                    } else if (r == LapValidator.Result.LAP) {
                        double lap = p.getLapTimes().get(p.getLapTimes().size() - 1);
                        listener.onLapCompleted(p, lap, lap <= p.getBestLap() + 1e-9);
                    }
                }
                updateProgress();
                finishIfDone();
            }
            case FINISHED -> { }
        }
    }

    private void finishIfDone() {
        boolean anyFinished = false;
        for (Player p : players) if (p.hasFinished()) anyFinished = true;
        if (!anyFinished) return;

        List<Player> standings = new ArrayList<>(players);
        standings.sort(RaceController::order);
        Player first = standings.get(0);
        Player second = standings.get(1);
        boolean draw = second.hasFinished() && lead(first, second) == 0;

        for (Player p : players) {
            p.getVehicle().resetForRespawn();
            p.setThrottle(false);
            p.setBraking(false);
            p.setHandbraking(false);
            p.setNitroActive(false);
        }
        phase = Phase.FINISHED;
        timer.stop();
        input.clear();
        result = new RaceResult(draw ? null : first, standings, first.getFinishTime());
        listener.onRaceFinish(result);
    }

    private void updateProgress() {
        double len = track.getLength();
        for (Player p : players) {
            TrackProbe probe = track.probe(p.getVehicle().getX(), p.getVehicle().getY());
            double s = probe.s();
            if (p.isFinishArmed() && s < len * 0.5) s += len;
            else if (p.getNextCheckpoint() == 0 && s > len * 0.5) s -= len;
            p.setProgress(p.getCompletedLaps() * len + s);
        }
    }
}
