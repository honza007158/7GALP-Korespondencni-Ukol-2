package cz.osu;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-segment cubic Bezier outline of a Times New Roman-style serif letter 'S'
 * in normalized [0, 1]^2 coordinates (y pointing downward).
 */
public final class LetterSOutline {
    private LetterSOutline() {
    }

    public static List<BezierCurve> segments() {
        Point2D p0 = new Point2D(0.70, 0.13);
        Point2D p1 = new Point2D(0.70, 0.30);
        Point2D p2 = new Point2D(0.52, 0.18);
        Point2D p3 = new Point2D(0.37, 0.31);
        Point2D p4 = new Point2D(0.56, 0.46);
        Point2D p5 = new Point2D(0.77, 0.70);
        Point2D p6 = new Point2D(0.49, 0.90);
        Point2D p7 = new Point2D(0.28, 0.87);
        Point2D p8 = new Point2D(0.25, 0.90);
        Point2D p9 = new Point2D(0.25, 0.69);
        Point2D p10 = new Point2D(0.48, 0.85);
        Point2D p11 = new Point2D(0.66, 0.72);
        Point2D p12 = new Point2D(0.46, 0.55);
        Point2D p13 = new Point2D(0.26, 0.32);
        Point2D p14 = new Point2D(0.51, 0.12);
        Point2D p15 = new Point2D(0.68, 0.14);

        return List.of(
                lineSegment(p0, p1),
                new BezierCurve(p1, new Point2D(0.67, 0.25), new Point2D(0.62, 0.18), p2),
                new BezierCurve(p2, new Point2D(0.41, 0.18), new Point2D(0.37, 0.24), p3),
                new BezierCurve(p3, new Point2D(0.37, 0.39), new Point2D(0.46, 0.42), p4),
                new BezierCurve(p4, new Point2D(0.72, 0.52), new Point2D(0.77, 0.60), p5),
                new BezierCurve(p5, new Point2D(0.77, 0.83), new Point2D(0.65, 0.90), p6),
                new BezierCurve(p6, new Point2D(0.40, 0.90), new Point2D(0.33, 0.87), p7),
                new BezierCurve(p7, new Point2D(0.26, 0.87), new Point2D(0.26, 0.89), p8),
                lineSegment(p8, p9),
                new BezierCurve(p9, new Point2D(0.28, 0.75), new Point2D(0.34, 0.85), p10),
                new BezierCurve(p10, new Point2D(0.60, 0.85), new Point2D(0.66, 0.80), p11),
                new BezierCurve(p11, new Point2D(0.66, 0.63), new Point2D(0.57, 0.59), p12),
                new BezierCurve(p12, new Point2D(0.31, 0.49), new Point2D(0.26, 0.41), p13),
                new BezierCurve(p13, new Point2D(0.26, 0.19), new Point2D(0.37, 0.12), p14),
                new BezierCurve(p14, new Point2D(0.59, 0.12), new Point2D(0.64, 0.14), p15),
                lineSegment(p15, p0)
        );
    }

    public static List<Point2D> sampleOutline(double step, double offsetX, double offsetY, double scale) {
        if (!Double.isFinite(step) || step <= 0 || step > 1) {
            throw new IllegalArgumentException("Discretization step d must be in (0, 1]");
        }
        List<BezierCurve> curves = segments();
        int intervals = (int) Math.ceil(1.0 / step);
        List<Point2D> points = new ArrayList<>(curves.size() * intervals + 1);

        for (int s = 0; s < curves.size(); s++) {
            BezierCurve curve = curves.get(s);
            for (int i = 0; i < intervals; i++) {
                if (s > 0 && i == 0) {
                    continue;
                }
                double t = i * step;
                if (t < 1.0) {
                    points.add(transform(curve.getPoint(t), offsetX, offsetY, scale));
                }
            }
            points.add(transform(curve.getPoint(1.0), offsetX, offsetY, scale));
        }
        return List.copyOf(points);
    }

    private static BezierCurve lineSegment(Point2D a, Point2D b) {
        return new BezierCurve(
                a,
                new Point2D(a.x + (b.x - a.x) / 3.0, a.y + (b.y - a.y) / 3.0),
                new Point2D(a.x + 2.0 * (b.x - a.x) / 3.0, a.y + 2.0 * (b.y - a.y) / 3.0),
                b
        );
    }

    private static Point2D transform(Point2D p, double offsetX, double offsetY, double scale) {
        return new Point2D(offsetX + p.x * scale, offsetY + p.y * scale);
    }
}
