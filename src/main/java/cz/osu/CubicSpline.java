package cz.osu;

import java.awt.*;
import java.util.ArrayList;

public class CubicSpline {
    public ArrayList<Point2D> points;
    public ArrayList<BezierCurve> segments;

    public CubicSpline(ArrayList<Point2D> points) {
        if (points == null || points.size() < 3) { throw new IllegalArgumentException("A spline requires at least three interpolation points"); }

        this.points = points;
        this.segments = new ArrayList<>();
        buildSegments();
    }

    private void buildSegments() {
        int n = points.size();
        ArrayList<Point2D> leftHandles = new ArrayList<>(n);
        ArrayList<Point2D> rightHandles = new ArrayList<>(n);

        // Step 2 & 3: P0 = P1, Pn+1 = Pn, and Li, Ri = Pi -/+ (Pi+1 - Pi-1) / 6
        for (int i = 0; i < n; i++) {
            Point2D prev = i == 0 ? points.get(0) : points.get(i - 1);
            Point2D curr = points.get(i);
            Point2D next = i == n - 1 ? points.get(n - 1) : points.get(i + 1);

            double tx = (next.x - prev.x) / 6.0;
            double ty = (next.y - prev.y) / 6.0;

            leftHandles.add(new Point2D(curr.x - tx, curr.y - ty));
            rightHandles.add(new Point2D(curr.x + tx, curr.y + ty));
        }

        // Step 4: cubic Bezier segment for each (Pi, Ri, Li+1, Pi+1)
        for (int i = 0; i < n - 1; i++) {
            segments.add(new BezierCurve(
                    points.get(i),
                    rightHandles.get(i),
                    leftHandles.get(i + 1),
                    points.get(i + 1)
            ));
        }
    }

    public ArrayList<Point2D> sample(double step) {
        if (!Double.isFinite(step) || step <= 0 || step > 1) { throw new IllegalArgumentException("Discretization step d must be in (0, 1]"); }

        double intervalCount = Math.ceil(1.0 / step);
        if (intervalCount > 1_000_000) { throw new IllegalArgumentException("Discretization step creates too many samples"); }
        int intervals = (int) intervalCount;

        ArrayList<Point2D> samples = new ArrayList<>(segments.size() * intervals + 1);
        for (int s = 0; s < segments.size(); s++) {
            BezierCurve segment = segments.get(s);
            for (int i = 0; i < intervals; i++) {
                if (s > 0 && i == 0) continue;
                double t = i * step;
                if (t < 1.0) {
                    samples.add(segment.getPoint(t));
                }
            }
            samples.add(segment.getPoint(1.0));
        }
        return samples;
    }

    public void draw(V_RAM vram, Color color, double step) {
        ArrayList<Point2D> samples = sample(step);
        if (samples.size() < 2) return;

        Point last = samples.get(0).getIntPoint();
        for (int i = 1; i < samples.size(); i++) {
            Point current = samples.get(i).getIntPoint();
            LineDrawing.drawLine(last, current, color, vram);
            last = current;
        }
    }
}
