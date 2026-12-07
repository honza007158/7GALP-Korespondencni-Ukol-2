package cz.osu;

import java.util.List;

/**
 * Finds optimal parameters (xi, upsilon) for the degree-4 Bezier curve
 * P0 = P4 = (0, -1), P1 = (-xi, -1), P2 = (0, upsilon), P3 = (xi, -1)
 * approximating the unit circle x^2 + y^2 = 1.
 */
public final class CircleApproximation {
    private static final int ERROR_SAMPLE_COUNT = 200;

    public record Result(
            double xi,
            double upsilon,
            double maxRadialError,
            double rmsRadialError,
            GeneralBezierCurve curve
    ) {
    }

    private CircleApproximation() {
    }

    public static GeneralBezierCurve createCurve(double xi, double upsilon) {
        return new GeneralBezierCurve(List.of(
                new Point2D(0, -1),
                new Point2D(-xi, -1),
                new Point2D(0, upsilon),
                new Point2D(xi, -1),
                new Point2D(0, -1)
        ));
    }

    public static Result findOptimal() {
        double bestXi = 2.0;
        double bestUpsilon = 4.3;
        double bestError = evaluateMaxRadialError(bestXi, bestUpsilon);

        // Coarse grid search over plausible parameter bounds.
        for (double xi = 0.5; xi <= 4.0; xi += 0.05) {
            for (double upsilon = 2.5; upsilon <= 5.5; upsilon += 0.05) {
                double err = evaluateMaxRadialError(xi, upsilon);
                if (err < bestError) {
                    bestError = err;
                    bestXi = xi;
                    bestUpsilon = upsilon;
                }
            }
        }

        // Pattern-search refinement around the coarse optimum.
        double step = 0.025;
        double[][] directions = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1},
                {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
        };
        for (int iter = 0; iter < 40; iter++) {
            boolean improved = false;
            for (double[] dir : directions) {
                double candXi = bestXi + dir[0] * step;
                double candUpsilon = bestUpsilon + dir[1] * step;
                double err = evaluateMaxRadialError(candXi, candUpsilon);
                if (err < bestError) {
                    bestError = err;
                    bestXi = candXi;
                    bestUpsilon = candUpsilon;
                    improved = true;
                }
            }
            if (!improved) {
                step *= 0.5;
            }
        }

        GeneralBezierCurve curve = createCurve(bestXi, bestUpsilon);
        double rms = evaluateRmsRadialError(curve);
        return new Result(bestXi, bestUpsilon, bestError, rms, curve);
    }

    public static double evaluateMaxRadialError(double xi, double upsilon) {
        GeneralBezierCurve curve = createCurve(xi, upsilon);
        double maxErr = 0.0;
        for (int i = 0; i <= ERROR_SAMPLE_COUNT; i++) {
            double t = (double) i / ERROR_SAMPLE_COUNT;
            Point2D p = curve.getPoint(t);
            double r = Math.hypot(p.x, p.y);
            double err = Math.abs(r - 1.0);
            if (err > maxErr) {
                maxErr = err;
            }
        }
        return maxErr;
    }

    private static double evaluateRmsRadialError(GeneralBezierCurve curve) {
        double sumSq = 0.0;
        for (int i = 0; i <= ERROR_SAMPLE_COUNT; i++) {
            double t = (double) i / ERROR_SAMPLE_COUNT;
            Point2D p = curve.getPoint(t);
            double err = Math.hypot(p.x, p.y) - 1.0;
            sumSq += err * err;
        }
        return Math.sqrt(sumSq / (ERROR_SAMPLE_COUNT + 1));
    }
}
