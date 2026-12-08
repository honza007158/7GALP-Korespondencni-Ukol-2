package cz.osu;

public class BezierCurve {
    public Point2D p0;
    public Point2D p1;
    public Point2D p2;
    public Point2D p3;

    public BezierCurve(Point2D p0, Point2D p1, Point2D p2, Point2D p3) {
        this.p0 = p0;
        this.p1 = p1;
        this.p2 = p2;
        this.p3 = p3;
    }

    public Point2D getPoint(double t) {
        if (!Double.isFinite(t) || t < 0 || t > 1) { throw new IllegalArgumentException("Curve parameter t must be in [0, 1]"); }

        // Monomial coefficients evaluated via Horner's method
        double x0 = p0.x;
        double x1 = 3.0 * (p1.x - p0.x);
        double x2 = 3.0 * (p0.x - 2.0 * p1.x + p2.x);
        double x3 = -p0.x + 3.0 * (p1.x - p2.x) + p3.x;

        double y0 = p0.y;
        double y1 = 3.0 * (p1.y - p0.y);
        double y2 = 3.0 * (p0.y - 2.0 * p1.y + p2.y);
        double y3 = -p0.y + 3.0 * (p1.y - p2.y) + p3.y;

        double x = ((x3 * t + x2) * t + x1) * t + x0;
        double y = ((y3 * t + y2) * t + y1) * t + y0;

        return new Point2D(x, y);
    }
}
