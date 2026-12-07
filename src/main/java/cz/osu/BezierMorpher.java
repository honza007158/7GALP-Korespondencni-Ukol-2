package cz.osu;

import java.util.ArrayList;
import java.util.List;

/**
 * Linearly interpolates between pairs of Bezier curves or multi-segment Bezier splines.
 */
public final class BezierMorpher {
    private BezierMorpher() {
    }

    public static BezierCurve interpolate(BezierCurve from, BezierCurve to, double alpha) {
        validateAlpha(alpha);
        return new BezierCurve(
                lerp(from.p0, to.p0, alpha),
                lerp(from.p1, to.p1, alpha),
                lerp(from.p2, to.p2, alpha),
                lerp(from.p3, to.p3, alpha)
        );
    }

    public static GeneralBezierCurve interpolate(
            GeneralBezierCurve from,
            GeneralBezierCurve to,
            double alpha
    ) {
        validateAlpha(alpha);
        if (from.degree() != to.degree()) {
            throw new IllegalArgumentException("Curves must have the same degree to morph");
        }
        List<Point2D> a = from.controlPoints();
        List<Point2D> b = to.controlPoints();
        List<Point2D> result = new ArrayList<>(a.size());
        for (int i = 0; i < a.size(); i++) {
            result.add(lerp(a.get(i), b.get(i), alpha));
        }
        return new GeneralBezierCurve(result);
    }

    public static List<BezierCurve> interpolateSegments(
            List<BezierCurve> from,
            List<BezierCurve> to,
            double alpha
    ) {
        validateAlpha(alpha);
        if (from.size() != to.size()) {
            throw new IllegalArgumentException("Segment lists must have the same length to morph");
        }
        List<BezierCurve> result = new ArrayList<>(from.size());
        for (int i = 0; i < from.size(); i++) {
            result.add(interpolate(from.get(i), to.get(i), alpha));
        }
        return List.copyOf(result);
    }

    /**
     * Two-segment cubic Bezier representation of a 'C' shape (in normalized [0, 1]^2 space).
     */
    public static List<BezierCurve> letterCSegments() {
        return List.of(
                new BezierCurve(
                        new Point2D(0.75, 0.22),
                        new Point2D(0.45, 0.05),
                        new Point2D(0.20, 0.28),
                        new Point2D(0.22, 0.50)
                ),
                new BezierCurve(
                        new Point2D(0.22, 0.50),
                        new Point2D(0.20, 0.72),
                        new Point2D(0.45, 0.95),
                        new Point2D(0.75, 0.78)
                )
        );
    }

    /**
     * Two-segment cubic Bezier representation of an 'S' spine (in normalized [0, 1]^2 space).
     */
    public static List<BezierCurve> letterSSegments() {
        return List.of(
                new BezierCurve(
                        new Point2D(0.74, 0.22),
                        new Point2D(0.42, 0.06),
                        new Point2D(0.18, 0.34),
                        new Point2D(0.50, 0.50)
                ),
                new BezierCurve(
                        new Point2D(0.50, 0.50),
                        new Point2D(0.82, 0.66),
                        new Point2D(0.58, 0.94),
                        new Point2D(0.24, 0.78)
                )
        );
    }

    private static Point2D lerp(Point2D a, Point2D b, double alpha) {
        double oneMinusAlpha = 1.0 - alpha;
        return new Point2D(
                oneMinusAlpha * a.x + alpha * b.x,
                oneMinusAlpha * a.y + alpha * b.y
        );
    }

    private static void validateAlpha(double alpha) {
        if (!Double.isFinite(alpha) || alpha < 0.0 || alpha > 1.0) {
            throw new IllegalArgumentException("Morph parameter alpha must be in [0, 1]");
        }
    }
}
