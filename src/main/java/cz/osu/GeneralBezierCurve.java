package cz.osu;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Bezier curve of arbitrary degree m >= 1 defined by m + 1 control points.
 */
public class GeneralBezierCurve {
    private static final int MAX_INTERVALS = 1_000_000;

    private final List<Point2D> controlPoints;

    public GeneralBezierCurve(List<Point2D> controlPoints) {
        List<Point2D> copy = List.copyOf(controlPoints);
        if (copy.size() < 2) {
            throw new IllegalArgumentException("A Bezier curve requires at least two control points");
        }
        this.controlPoints = copy;
    }

    public int degree() {
        return controlPoints.size() - 1;
    }

    public List<Point2D> controlPoints() {
        return controlPoints;
    }

    /**
     * Evaluates the curve at parameter t in [0, 1] using De Casteljau's algorithm.
     */
    public Point2D getPoint(double t) {
        if (!Double.isFinite(t) || t < 0 || t > 1) {
            throw new IllegalArgumentException("Curve parameter t must be in [0, 1]");
        }

        int n = controlPoints.size();
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int i = 0; i < n; i++) {
            Point2D p = controlPoints.get(i);
            xs[i] = p.x;
            ys[i] = p.y;
        }

        double oneMinusT = 1.0 - t;
        for (int level = 1; level < n; level++) {
            for (int i = 0; i < n - level; i++) {
                xs[i] = oneMinusT * xs[i] + t * xs[i + 1];
                ys[i] = oneMinusT * ys[i] + t * ys[i + 1];
            }
        }
        return new Point2D(xs[0], ys[0]);
    }

    public List<Point2D> sample(double step) {
        if (!Double.isFinite(step) || step <= 0 || step > 1) {
            throw new IllegalArgumentException("Discretization step d must be in (0, 1]");
        }

        double intervalCount = Math.ceil(1.0 / step);
        if (intervalCount > MAX_INTERVALS) {
            throw new IllegalArgumentException("Discretization step creates too many samples");
        }
        int intervals = (int) intervalCount;

        List<Point2D> samples = new ArrayList<>(intervals + 1);
        for (int i = 0; i < intervals; i++) {
            double t = i * step;
            if (t < 1.0) {
                samples.add(getPoint(t));
            }
        }
        samples.add(getPoint(1.0));
        return List.copyOf(samples);
    }
}
