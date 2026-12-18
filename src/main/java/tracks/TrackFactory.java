package tracks;

import app.GameConfig;
import objects.Boost;
import objects.Obstacle;
import objects.OilSpill;
import objects.TrackObject;
import tracks.TrackGeometry.Corner;
import tracks.TrackGeometry.PathPoint;
import java.util.ArrayList;
import java.util.List;

public final class TrackFactory {
    private TrackFactory() {}

    public static Track create(TrackTheme theme) {
        return switch (theme) {
            case GREEN_VALLEY -> greenValley();
            case DESERT_SPEEDWAY -> desert();
            case NEON_CITY -> neon();
            case SNOW_MOUNTAIN -> snow();
            case INDUSTRIAL_CIRCUIT -> industrial();
            case MAGMA_RUN -> magmaRun();
            case CORAL_BAY -> coralBay();
            case REDWOOD_PASS -> redwoodPass();
        };
    }

    private static Track greenValley() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(170, 590, 130), c(1070, 590, 170), c(1150, 300, 140), c(900, 140, 110),
                c(760, 250, 90), c(600, 130, 100), c(300, 130, 140), c(130, 330, 130)), 8);
        l.obstacle(l.geo.legMid(1), 26, Obstacle.Style.CONE);
        l.obstacle(l.geo.legMid(5), -24, Obstacle.Style.TIRES);
        l.obstacle(l.geo.legMid(7), 24, Obstacle.Style.CONE);
        l.obstacle(l.geo.apex(4) + 40, 0, Obstacle.Style.CONE);
        l.boost(l.geo.legMid(2), 0);
        l.boost(l.geo.legMid(6), 0);
        return l.finish(TrackTheme.GREEN_VALLEY, 4);
    }

    private static Track desert() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(160, 590, 120), c(1000, 590, 150), c(1150, 380, 140), c(1080, 120, 100),
                c(480, 120, 130), c(270, 270, 90), c(130, 420, 90)), 8);
        l.obstacle(l.geo.legMid(1), 28, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(3), -26, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(4), 20, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(5), -22, Obstacle.Style.ROCK);
        l.boost(l.geo.legMid(1) - 120, 0);
        l.boost(l.geo.legMid(3) + 40, 0);
        return l.finish(TrackTheme.DESERT_SPEEDWAY, 4);
    }

    private static Track neon() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(150, 590, 60), c(600, 590, 80), c(660, 470, 80), c(820, 470, 80), c(880, 590, 80),
                c(1150, 590, 80), c(1150, 310, 80), c(960, 310, 80), c(880, 150, 80), c(560, 150, 80),
                c(480, 290, 80), c(300, 290, 80), c(150, 400, 80)), 8);
        l.oil(l.geo.legMid(4), -16);
        l.oil(l.geo.legMid(8), 14);
        l.obstacle(l.geo.legMid(5), 26, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(10), -24, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(12), 24, Obstacle.Style.BARREL);
        l.boost(l.geo.legMid(6), 0);
        l.boost(l.geo.legMid(2), 0);
        return l.finish(TrackTheme.NEON_CITY, 6);
    }

    private static Track snow() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(150, 560, 100), c(450, 560, 100), c(560, 400, 90), c(760, 590, 100), c(1150, 580, 120),
                c(1150, 300, 100), c(900, 300, 90), c(850, 130, 100), c(560, 130, 100), c(450, 300, 90),
                c(300, 250, 90), c(140, 130, 90)), 8);
        l.obstacle(l.geo.legMid(2), 26, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(5), -24, Obstacle.Style.CONE);
        l.obstacle(l.geo.legMid(8), 22, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(10), -20, Obstacle.Style.CONE);
        l.boost(l.geo.legMid(4), 0);
        l.boost(l.geo.legMid(7), 0);
        return l.finish(TrackTheme.SNOW_MOUNTAIN, 5);
    }

    private static Track industrial() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(170, 590, 100), c(1030, 590, 100), c(1150, 470, 90), c(1150, 200, 100), c(930, 120, 90),
                c(770, 260, 80), c(600, 140, 80), c(300, 130, 100), c(300, 300, 70), c(180, 410, 70)), 8);
        l.oil(l.geo.legMid(3), -14);
        l.oil(l.geo.legMid(7), 16);
        l.obstacle(l.geo.legMid(1), 26, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(2), -24, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(6), 22, Obstacle.Style.TIRES);
        l.boost(l.geo.legMid(1) - 140, 0);
        l.boost(l.geo.legMid(8), 0);
        return l.finish(TrackTheme.INDUSTRIAL_CIRCUIT, 5);
    }

    private static Track magmaRun() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(170, 590, 90), c(740, 590, 100), c(880, 490, 80), c(1040, 590, 90), c(1160, 470, 90),
                c(1160, 230, 100), c(980, 110, 90), c(800, 240, 70), c(640, 120, 80), c(420, 120, 110),
                c(230, 260, 90), c(160, 430, 60)), 8);
        l.obstacle(l.geo.legMid(4), 26, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(8), 22, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(10), -24, Obstacle.Style.ROCK);
        l.oil(l.geo.legMid(1), -14);
        l.oil(l.geo.legMid(7), 14);
        l.boost(l.geo.legMid(5), 0);
        l.boost(l.geo.legMid(9), 0);
        return l.finish(TrackTheme.MAGMA_RUN, 6);
    }

    private static Track coralBay() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(170, 590, 130), c(690, 590, 120), c(830, 450, 90), c(1010, 480, 100), c(1160, 320, 110),
                c(1000, 150, 100), c(720, 130, 100), c(540, 290, 90), c(340, 150, 100), c(140, 260, 100)), 8);
        l.obstacle(l.geo.legMid(2), 24, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(4), -22, Obstacle.Style.CONE);
        l.obstacle(l.geo.legMid(6), 20, Obstacle.Style.BARREL);
        l.obstacle(l.geo.legMid(8), -22, Obstacle.Style.CONE);
        l.oil(l.geo.legMid(7), 12);
        l.boost(l.geo.legMid(1), 0);
        l.boost(l.geo.legMid(5), 0);
        return l.finish(TrackTheme.CORAL_BAY, 5);
    }

    private static Track redwoodPass() {
        Layout l = new Layout();
        l.geo = TrackGeometry.build(List.of(
                c(160, 590, 120), c(1010, 590, 130), c(1160, 430, 110), c(1120, 250, 90), c(900, 130, 100),
                c(700, 260, 80), c(500, 110, 110), c(150, 170, 100)), 8);
        l.obstacle(l.geo.legMid(1), 24, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(3), -22, Obstacle.Style.TIRES);
        l.obstacle(l.geo.legMid(5), 22, Obstacle.Style.ROCK);
        l.obstacle(l.geo.legMid(6), -24, Obstacle.Style.TIRES);
        l.oil(l.geo.legMid(7), 14);
        l.boost(l.geo.legMid(2), 0);
        l.boost(l.geo.legMid(4), 0);
        return l.finish(TrackTheme.REDWOOD_PASS, 5);
    }

    private static Corner c(double x, double y, double r) { return new Corner(x, y, r); }

    private static final class Layout {
        TrackGeometry geo;
        final List<TrackObject> objects = new ArrayList<>();

        Layout(double... ignored) {}

        void obstacle(double s, double lateral, Obstacle.Style style) {
            PathPoint p = geo.pointAt(s);
            objects.add(new Obstacle(p.x() - Math.sin(p.angle()) * lateral, p.y() + Math.cos(p.angle()) * lateral, style));
        }

        void oil(double s, double lateral) {
            PathPoint p = geo.pointAt(s);
            objects.add(new OilSpill(p.x() - Math.sin(p.angle()) * lateral, p.y() + Math.cos(p.angle()) * lateral));
        }

        void boost(double s, double lateral) {
            PathPoint p = geo.pointAt(s);
            objects.add(new Boost(p.x() - Math.sin(p.angle()) * lateral, p.y() + Math.cos(p.angle()) * lateral, p.angle()));
        }

        Track finish(TrackTheme theme, int checkpointCount) {
            double len = geo.length();
            double gateWidth = 2 * (GameConfig.ROAD_HALF_WIDTH + GameConfig.SHOULDER_WIDTH);

            List<Checkpoint> cps = new ArrayList<>();
            for (int i = 0; i < checkpointCount; i++) {
                PathPoint p = geo.pointAt(len * (i + 1) / (checkpointCount + 1));
                cps.add(new Checkpoint(i, new Gate(p.x(), p.y(), p.angle(), gateWidth, 70)));
            }
            PathPoint f = geo.pointAt(0);
            Gate finishLine = new Gate(f.x(), f.y(), f.angle(), gateWidth, 36);

            StartPosition[] starts = {grid(len - 60, -22), grid(len - 130, 22)};
            return new Track(theme, geo, cps, finishLine, objects, starts);
        }

        private StartPosition grid(double s, double lateral) {
            PathPoint p = geo.pointAt(s);
            return new StartPosition(p.x() - Math.sin(p.angle()) * lateral, p.y() + Math.cos(p.angle()) * lateral, p.angle());
        }
    }
}
