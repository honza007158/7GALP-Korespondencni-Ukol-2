package cz.osu;

import java.util.Objects;

public class BezierCurve {
    public Point2D p0;
    public Point2D p1;
    public Point2D p2;
    public Point2D p3;

    private Point2D cachedP0;
    private Point2D cachedP1;
    private Point2D cachedP2;
    private Point2D cachedP3;
    private double cachedP0X;
    private double cachedP0Y;
    private double cachedP1X;
    private double cachedP1Y;
    private double cachedP2X;
    private double cachedP2Y;
    private double cachedP3X;
    private double cachedP3Y;
    private double x0;
    private double x1;
    private double x2;
    private double x3;
    private double y0;
    private double y1;
    private double y2;
    private double y3;

    public BezierCurve(Point2D p0, Point2D p1, Point2D p2, Point2D p3) {
        this.p0 = Objects.requireNonNull(p0);
        this.p1 = Objects.requireNonNull(p1);
        this.p2 = Objects.requireNonNull(p2);
        this.p3 = Objects.requireNonNull(p3);
        updateCoefficients();
    }

    public Point2D getPoint(double t) {
        if (!Double.isFinite(t) || t < 0 || t > 1) {
            throw new IllegalArgumentException("Curve parameter t must be in [0, 1]");
        }

        updateCoefficientsIfControlPointsChanged();

        double x = ((x3 * t + x2) * t + x1) * t + x0;
        double y = ((y3 * t + y2) * t + y1) * t + y0;

        return new Point2D(x, y);
    }

    private void updateCoefficientsIfControlPointsChanged() {
        if (p0 != cachedP0 || p1 != cachedP1 || p2 != cachedP2 || p3 != cachedP3
                || p0.x != cachedP0X || p0.y != cachedP0Y
                || p1.x != cachedP1X || p1.y != cachedP1Y
                || p2.x != cachedP2X || p2.y != cachedP2Y
                || p3.x != cachedP3X || p3.y != cachedP3Y) {
            updateCoefficients();
        }
    }

    private void updateCoefficients() {
        cachedP0 = p0;
        cachedP1 = p1;
        cachedP2 = p2;
        cachedP3 = p3;

        cachedP0X = p0.x;
        cachedP0Y = p0.y;
        cachedP1X = p1.x;
        cachedP1Y = p1.y;
        cachedP2X = p2.x;
        cachedP2Y = p2.y;
        cachedP3X = p3.x;
        cachedP3Y = p3.y;

        x0 = p0.x;
        x1 = 3 * (p1.x - p0.x);
        x2 = 3 * (p0.x - 2 * p1.x + p2.x);
        x3 = -p0.x + 3 * p1.x - 3 * p2.x + p3.x;
        y0 = p0.y;
        y1 = 3 * (p1.y - p0.y);
        y2 = 3 * (p0.y - 2 * p1.y + p2.y);
        y3 = -p0.y + 3 * p1.y - 3 * p2.y + p3.y;
    }
}
