package cz.osu;

import java.awt.Point;

public class Point2D {
    public double x;
    public double y;

    public Point2D(double x, double y) {
        this.x = requireFinite(x);
        this.y = requireFinite(y);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = requireFinite(x);
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = requireFinite(y);
    }

    public Point getIntPoint() {
        return new Point((int) Math.round(x), (int) Math.round(y));
    }

    public Point2D add(Point2D other) {
        return new Point2D(x + other.x, y + other.y);
    }

    public Point2D subtract(Point2D other) {
        return new Point2D(x - other.x, y - other.y);
    }

    public Point2D scale(double factor) {
        return new Point2D(x * factor, y * factor);
    }

    @Override
    public String toString() {
        return "Point2D{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }

    private static double requireFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Point coordinates must be finite");
        }
        return value;
    }
}
