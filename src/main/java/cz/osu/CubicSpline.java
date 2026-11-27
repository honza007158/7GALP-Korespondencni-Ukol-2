package cz.osu;

import java.util.ArrayList;
import java.util.List;

public class CubicSpline {
    private static final int MAX_INTERVALS_PER_SEGMENT = 1_000_000;

    private final List<BezierCurve> segments;

    public CubicSpline(List<Point2D> interpolationPoints) {
        List<Point2D> points = List.copyOf(interpolationPoints);
        if (points.size() < 3) {
            throw new IllegalArgumentException("A spline requires at least three interpolation points");
        }

        List<Point2D> leftHandles = new ArrayList<>(points.size());
        List<Point2D> rightHandles = new ArrayList<>(points.size());
        for (int i = 0; i < points.size(); i++) {
            Point2D previous = i == 0 ? points.get(0) : points.get(i - 1);
            Point2D current = points.get(i);
            Point2D next = i == points.size() - 1 ? points.get(i) : points.get(i + 1);
            Point2D tangent = next.subtract(previous).scale(1.0 / 6.0);

            leftHandles.add(current.subtract(tangent));
            rightHandles.add(current.add(tangent));
        }

        List<BezierCurve> builtSegments = new ArrayList<>(points.size() - 1);
        for (int i = 0; i < points.size() - 1; i++) {
            builtSegments.add(new BezierCurve(
                    points.get(i),
                    rightHandles.get(i),
                    leftHandles.get(i + 1),
                    points.get(i + 1)
            ));
        }
        segments = List.copyOf(builtSegments);
    }

    public List<BezierCurve> segments() {
        return segments;
    }

    public List<Point2D> sample(double step) {
        if (!Double.isFinite(step) || step <= 0 || step > 1) {
            throw new IllegalArgumentException("Discretization step d must be in (0, 1]");
        }

        double intervalCount = Math.ceil(1.0 / step);
        if (intervalCount > MAX_INTERVALS_PER_SEGMENT) {
            throw new IllegalArgumentException("Discretization step creates too many samples");
        }
        int intervals = (int) intervalCount;

        List<Point2D> samples = new ArrayList<>(segments.size() * intervals + 1);
        for (int segmentIndex = 0; segmentIndex < segments.size(); segmentIndex++) {
            BezierCurve segment = segments.get(segmentIndex);
            for (int sampleIndex = 0; sampleIndex < intervals; sampleIndex++) {
                if (segmentIndex > 0 && sampleIndex == 0) {
                    continue;
                }

                double t = sampleIndex * step;
                if (t < 1) {
                    samples.add(segment.getPoint(t));
                }
            }
            samples.add(segment.getPoint(1));
        }
        return List.copyOf(samples);
    }
}
