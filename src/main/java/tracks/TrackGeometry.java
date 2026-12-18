package tracks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class TrackGeometry {
    public record Corner(double x, double y, double radius) {}
    public record PathPoint(double x, double y, double angle) {}

    private final double[] xs, ys, cum;
    private final double length;
    private final int n;
    private final double[] apex, legMid;

    private TrackGeometry(double[] xs, double[] ys, double[] cum, double[] apex, double[] legMid) {
        this.xs = xs; this.ys = ys; this.cum = cum; this.n = xs.length;
        this.length = cum[n];
        this.apex = apex; this.legMid = legMid;
    }

    public static TrackGeometry build(List<Corner> corners, double step) {
        int c = corners.size();
        if (c < 3) throw new IllegalArgumentException("a circuit needs at least 3 corners");

        double[] tangentDist = new double[c];
        double[] legLen = new double[c];
        for (int i = 0; i < c; i++) {
            Corner p = corners.get(i), a = corners.get((i - 1 + c) % c), b = corners.get((i + 1) % c);
            legLen[i] = Math.hypot(b.x() - p.x(), b.y() - p.y());
            double ux = a.x() - p.x(), uy = a.y() - p.y(), wx = b.x() - p.x(), wy = b.y() - p.y();
            double lu = Math.hypot(ux, uy), lw = Math.hypot(wx, wy);
            double phi = Math.acos(Math.max(-1, Math.min(1, (ux * wx + uy * wy) / (lu * lw))));
            tangentDist[i] = p.radius() / Math.tan(phi / 2);
        }
        for (int i = 0; i < c; i++)
            if (tangentDist[i] + tangentDist[(i + 1) % c] > legLen[i] + 1e-6)
                throw new IllegalArgumentException("corners " + i + " and " + ((i + 1) % c) + " overlap; use smaller radii");

        List<double[]> pts = new ArrayList<>();
        int[] arcStart = new int[c], arcEnd = new int[c];
        for (int i = 0; i < c; i++) {
            Corner p = corners.get(i), a = corners.get((i - 1 + c) % c), b = corners.get((i + 1) % c);
            double ux = a.x() - p.x(), uy = a.y() - p.y(), wx = b.x() - p.x(), wy = b.y() - p.y();
            double lu = Math.hypot(ux, uy), lw = Math.hypot(wx, wy);
            ux /= lu; uy /= lu; wx /= lw; wy /= lw;
            double phi = Math.acos(Math.max(-1, Math.min(1, ux * wx + uy * wy)));
            double d = tangentDist[i], r = p.radius();
            double t1x = p.x() + ux * d, t1y = p.y() + uy * d, t2x = p.x() + wx * d, t2y = p.y() + wy * d;
            double bx = ux + wx, by = uy + wy, bl = Math.hypot(bx, by);
            double cd = r / Math.sin(phi / 2);
            double cx = p.x() + bx / bl * cd, cy = p.y() + by / bl * cd;
            double a1 = Math.atan2(t1y - cy, t1x - cx), a2 = Math.atan2(t2y - cy, t2x - cx);
            double da = a2 - a1;
            while (da > Math.PI) da -= 2 * Math.PI;
            while (da < -Math.PI) da += 2 * Math.PI;
            int k = Math.max(2, (int) Math.ceil(Math.abs(da) * r / step));
            arcStart[i] = pts.size();
            for (int j = 0; j <= k; j++) {
                double ang = a1 + da * j / k;
                pts.add(new double[]{cx + r * Math.cos(ang), cy + r * Math.sin(ang)});
            }
            arcEnd[i] = pts.size() - 1;
        }

        int m = pts.size();
        double[] rawCum = new double[m + 1];
        for (int j = 0; j < m; j++) {
            double[] a = pts.get(j), b = pts.get((j + 1) % m);
            rawCum[j + 1] = rawCum[j] + Math.hypot(b[0] - a[0], b[1] - a[1]);
        }
        double total = rawCum[m];

        List<double[]> rs = new ArrayList<>();
        for (int j = 0; j < m; j++) {
            double[] a = pts.get(j), b = pts.get((j + 1) % m);
            double len = rawCum[j + 1] - rawCum[j];
            int k = Math.max(1, (int) Math.ceil(len / step));
            for (int q = 0; q < k; q++)
                rs.add(new double[]{a[0] + (b[0] - a[0]) * q / k, a[1] + (b[1] - a[1]) * q / k, rawCum[j] + len * q / k});
        }
        int cnt = rs.size();

        double[] segAngle = new double[cnt];
        for (int i = 0; i < cnt; i++) {
            double[] a = rs.get(i), b = rs.get((i + 1) % cnt);
            segAngle[i] = Math.atan2(b[1] - a[1], b[0] - a[0]);
        }
        boolean[] straight = new boolean[cnt];
        for (int i = 0; i < cnt; i++) straight[i] = Math.abs(angleDiff(segAngle[i], segAngle[(i - 1 + cnt) % cnt])) < 0.012;
        int bestStart = 0, bestLen = 0, run = 0;
        for (int i = 0; i < 2 * cnt; i++) {
            if (straight[i % cnt]) {
                run++;
                if (run > bestLen && run <= cnt) { bestLen = run; bestStart = (i - run + 1 + cnt) % cnt; }
            } else run = 0;
        }
        int startIdx = bestLen < 10 ? 0 : (bestStart + (int) Math.round(bestLen * 0.7)) % cnt;
        double sOrigin = rs.get(startIdx)[2];

        double[] xs = new double[cnt], ys = new double[cnt], cum = new double[cnt + 1];
        for (int i = 0; i < cnt; i++) {
            double[] p = rs.get((startIdx + i) % cnt);
            xs[i] = p[0]; ys[i] = p[1];
        }
        for (int i = 0; i < cnt; i++)
            cum[i + 1] = cum[i] + Math.hypot(xs[(i + 1) % cnt] - xs[i], ys[(i + 1) % cnt] - ys[i]);

        double[] apex = new double[c], legMid = new double[c];
        for (int k = 0; k < c; k++) {
            apex[k] = rel(0.5 * (rawCum[arcStart[k]] + rawCum[arcEnd[k]]), sOrigin, total);
            double from = rawCum[arcEnd[k]];
            double to = k + 1 < c ? rawCum[arcStart[k + 1]] : total + rawCum[arcStart[0]];
            legMid[k] = rel(0.5 * (from + to), sOrigin, total);
        }
        return new TrackGeometry(xs, ys, cum, apex, legMid);
    }

    private static double rel(double s, double origin, double total) {
        double v = (s - origin) % total;
        return v < 0 ? v + total : v;
    }

    private static double angleDiff(double a, double b) {
        double d = a - b;
        while (d > Math.PI) d -= 2 * Math.PI;
        while (d < -Math.PI) d += 2 * Math.PI;
        return d;
    }

    public double length() { return length; }
    public int sampleCount() { return n; }
    public double sampleX(int i) { return xs[i]; }
    public double sampleY(int i) { return ys[i]; }
    public int cornerCount() { return apex.length; }

    public double apex(int k) { return apex[k]; }

    public double legMid(int k) { return legMid[k]; }

    public PathPoint pointAt(double s) {
        double v = s % length;
        if (v < 0) v += length;
        int i = Arrays.binarySearch(cum, 0, n + 1, v);
        if (i < 0) i = -i - 2;
        i = Math.max(0, Math.min(n - 1, i));
        double seg = cum[i + 1] - cum[i];
        double u = seg > 0 ? (v - cum[i]) / seg : 0;
        int j = (i + 1) % n;
        return new PathPoint(xs[i] + (xs[j] - xs[i]) * u, ys[i] + (ys[j] - ys[i]) * u,
                Math.atan2(ys[j] - ys[i], xs[j] - xs[i]));
    }

    public TrackProbe probe(double px, double py) {
        double best = Double.MAX_VALUE;
        int bi = 0;
        double bu = 0;
        for (int i = 0; i < n; i++) {
            int j = i + 1 == n ? 0 : i + 1;
            double ax = xs[i], ay = ys[i];
            double dx = xs[j] - ax, dy = ys[j] - ay;
            double len2 = dx * dx + dy * dy;
            double u = len2 > 0 ? ((px - ax) * dx + (py - ay) * dy) / len2 : 0;
            u = u < 0 ? 0 : (u > 1 ? 1 : u);
            double qx = ax + dx * u - px, qy = ay + dy * u - py;
            double d2 = qx * qx + qy * qy;
            if (d2 < best) { best = d2; bi = i; bu = u; }
        }
        int j = bi + 1 == n ? 0 : bi + 1;
        double dx = xs[j] - xs[bi], dy = ys[j] - ys[bi];
        double sl = Math.hypot(dx, dy);
        double cx = xs[bi] + dx * bu, cy = ys[bi] + dy * bu;
        return new TrackProbe(Math.sqrt(best), cx, cy, dx / sl, dy / sl, cum[bi] + sl * bu);
    }
}
