package cz.osu;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;

public class CubicSplineTest {
    private CubicSplineTest() {
    }

    public static void main(String[] args) {
        testHandleConstructionAndJoinContinuity();
        testOptimizedCubicEvaluation();
        testSamplingIncludesKnotsAndEndpoints();
        testSamplingDoesNotDuplicateEndpointsForDecimalSteps();
        testInvalidSplineInputs();
        testLineDrawingAcrossDirectionsAndBounds();
        testGeneralBezierDegree4MatchesBernstein();
        testCircleApproximationAccuracy();
        testBezierMorpherEndpointsAndMidpoint();
        testLetterSOutlineClosureAndScanlineFill();
        System.out.println("CubicSplineTest passed");
    }

    private static void testHandleConstructionAndJoinContinuity() {
        Point2D first = new Point2D(0, 0);
        Point2D middle = new Point2D(6, 0);
        Point2D last = new Point2D(12, 6);
        CubicSpline spline = new CubicSpline(List.of(first, middle, last));

        check(spline.segments().size() == 2, "A spline with three knots has two segments");
        BezierCurve firstSegment = spline.segments().get(0);
        BezierCurve secondSegment = spline.segments().get(1);
        check(pointsEqual(firstSegment.p1, new Point2D(1, 0)),
                "The first right handle uses the duplicated endpoint");
        check(pointsEqual(firstSegment.p2, new Point2D(4, -1)),
                "The incoming handle follows the KU2.pdf formula");
        check(pointsEqual(
                        secondSegment.p1.subtract(middle),
                        middle.subtract(firstSegment.p2)),
                "Incoming and outgoing handle offsets agree at the join");
        check(pointsEqual(firstSegment.p0, first), "A segment starts at its interpolation point");
        check(pointsEqual(firstSegment.p3, middle), "A segment ends at its interpolation point");
        check(pointsEqual(firstSegment.getPoint(0), first), "The cubic evaluates to its start at t=0");
        check(pointsEqual(firstSegment.getPoint(1), middle), "The cubic evaluates to its end at t=1");
    }

    private static void testSamplingIncludesKnotsAndEndpoints() {
        Point2D first = new Point2D(0, 0);
        Point2D middle = new Point2D(6, 0);
        Point2D last = new Point2D(12, 6);
        CubicSpline spline = new CubicSpline(List.of(first, middle, last));
        List<Point2D> samples = spline.sample(0.3);

        check(samples.size() == 9, "Sampling omits duplicate segment joins");
        check(pointsEqual(samples.get(0), first), "Sampling includes the first endpoint");
        check(pointsEqual(samples.get(4), middle), "Sampling includes the shared knot exactly once");
        check(pointsEqual(samples.get(samples.size() - 1), last),
                "Sampling includes the final endpoint");
    }

    private static void testOptimizedCubicEvaluation() {
        BezierCurve curve = new BezierCurve(
                new Point2D(0, 0),
                new Point2D(1, 3),
                new Point2D(3, 3),
                new Point2D(4, 0)
        );
        Point2D midpoint = curve.getPoint(0.5);

        check(Math.abs(midpoint.x - 2) < 1e-12, "The cubic evaluates x correctly");
        check(Math.abs(midpoint.y - 2.25) < 1e-12, "The cubic evaluates y correctly");
        for (double t : new double[]{0, 0.2, 0.5, 0.8, 1}) {
            check(pointsEqual(curve.getPoint(t), evaluateBernstein(curve, t)),
                    "The optimized polynomial matches the cubic Bernstein equation");
        }

        curve.p0.x = -2;
        curve.p1.y = 5;
        check(pointsEqual(curve.getPoint(0.37), evaluateBernstein(curve, 0.37)),
                "The optimized coefficients refresh after control points change");
    }

    private static Point2D evaluateBernstein(BezierCurve curve, double t) {
        double inverseT = 1 - t;
        double inverseTSquared = inverseT * inverseT;
        double tSquared = t * t;

        double x = inverseTSquared * inverseT * curve.p0.x
                + 3 * inverseTSquared * t * curve.p1.x
                + 3 * inverseT * tSquared * curve.p2.x
                + tSquared * t * curve.p3.x;
        double y = inverseTSquared * inverseT * curve.p0.y
                + 3 * inverseTSquared * t * curve.p1.y
                + 3 * inverseT * tSquared * curve.p2.y
                + tSquared * t * curve.p3.y;
        return new Point2D(x, y);
    }

    private static void testSamplingDoesNotDuplicateEndpointsForDecimalSteps() {
        CubicSpline spline = new CubicSpline(List.of(
                new Point2D(0, 0),
                new Point2D(6, 0),
                new Point2D(12, 6)
        ));
        List<Point2D> samples = spline.sample(0.1);

        check(samples.size() == 21,
                "A decimal step includes each shared knot once and each endpoint once");
    }

    private static void testInvalidSplineInputs() {
        expectIllegalArgument(() -> new CubicSpline(List.of(
                new Point2D(0, 0),
                new Point2D(1, 1)
        )), "A spline requires three interpolation points");

        CubicSpline spline = new CubicSpline(List.of(
                new Point2D(0, 0),
                new Point2D(1, 1),
                new Point2D(2, 0)
        ));
        expectIllegalArgument(() -> spline.sample(0), "A zero step is invalid");
        expectIllegalArgument(() -> spline.sample(-0.1), "A negative step is invalid");
        expectIllegalArgument(() -> spline.sample(1.1), "A step greater than one is invalid");
        expectIllegalArgument(() -> spline.sample(Double.NaN), "A NaN step is invalid");
        expectIllegalArgument(
                () -> spline.sample(Double.POSITIVE_INFINITY),
                "An infinite step is invalid"
        );
        expectIllegalArgument(
                () -> spline.sample(Double.MIN_VALUE),
                "A step that would generate too many samples is invalid"
        );
    }

    private static void testLineDrawingAcrossDirectionsAndBounds() {
        V_RAM vram = new V_RAM(10, 10);
        vram.clear(0, 10, 0, 10, 0, 0, 0);
        Color lineColor = Color.BLUE;
        int[][] octantEndpoints = {
                {8, 7}, {7, 8}, {3, 8}, {2, 7},
                {2, 3}, {3, 2}, {7, 2}, {8, 3}
        };
        for (int[] endpoint : octantEndpoints) {
            LineDrawing.drawLine(
                    new Point2D(5, 5),
                    new Point2D(endpoint[0], endpoint[1]),
                    lineColor,
                    vram
            );
            check(vram.getPixel(endpoint[0], endpoint[1]) == lineColor.getRGB(),
                    "Line rasterization handles every direction");
        }

        LineDrawing.drawLine(new Point2D(5, 8), new Point2D(5, 2), lineColor, vram);
        LineDrawing.drawLine(new Point2D(8, 5), new Point2D(1, 5), lineColor, vram);
        LineDrawing.drawLine(new Point2D(-3, 5), new Point2D(3, 5), lineColor, vram);

        check(vram.getPixel(5, 8) == lineColor.getRGB(), "Vertical lines work in reverse order");
        check(vram.getPixel(1, 5) == lineColor.getRGB(), "Horizontal lines work in reverse order");
        check(vram.getPixel(0, 5) == lineColor.getRGB(), "Lines are clipped at canvas bounds");

        BufferedImage image = vram.getImage();
        check(image.getRGB(1, 5) == lineColor.getRGB(), "The raster converts to a display image");
    }

    private static void testGeneralBezierDegree4MatchesBernstein() {
        List<Point2D> controls = List.of(
                new Point2D(0, -1),
                new Point2D(-2, -1),
                new Point2D(0, 4),
                new Point2D(2, -1),
                new Point2D(0, -1)
        );
        GeneralBezierCurve curve = new GeneralBezierCurve(controls);
        check(curve.degree() == 4, "Degree-4 curve has degree 4");

        for (double t : new double[]{0.0, 0.25, 0.5, 0.75, 1.0}) {
            double u = 1.0 - t;
            double b0 = u * u * u * u;
            double b1 = 4 * u * u * u * t;
            double b2 = 6 * u * u * t * t;
            double b3 = 4 * u * t * t * t;
            double b4 = t * t * t * t;

            double expectedX = b0 * controls.get(0).x + b1 * controls.get(1).x
                    + b2 * controls.get(2).x + b3 * controls.get(3).x + b4 * controls.get(4).x;
            double expectedY = b0 * controls.get(0).y + b1 * controls.get(1).y
                    + b2 * controls.get(2).y + b3 * controls.get(3).y + b4 * controls.get(4).y;
            check(pointsEqual(curve.getPoint(t), new Point2D(expectedX, expectedY)),
                    "GeneralBezierCurve matches degree-4 Bernstein polynomial");
        }
    }

    private static void testCircleApproximationAccuracy() {
        CircleApproximation.Result result = CircleApproximation.findOptimal();
        check(result.xi() > 0 && result.upsilon() > 0, "Optimal xi and upsilon are positive");
        check(pointsEqual(result.curve().getPoint(0), new Point2D(0, -1)),
                "Circle approximation starts at (0, -1)");
        check(pointsEqual(result.curve().getPoint(1), new Point2D(0, -1)),
                "Circle approximation ends at (0, -1)");
        check(result.maxRadialError() < 0.05,
                "Degree-4 Bezier curve approximates the unit circle within 5% radial error");
    }

    private static void testBezierMorpherEndpointsAndMidpoint() {
        List<BezierCurve> cSegments = BezierMorpher.letterCSegments();
        List<BezierCurve> sSegments = BezierMorpher.letterSSegments();

        List<BezierCurve> atStart = BezierMorpher.interpolateSegments(cSegments, sSegments, 0.0);
        List<BezierCurve> atEnd = BezierMorpher.interpolateSegments(cSegments, sSegments, 1.0);
        List<BezierCurve> atMid = BezierMorpher.interpolateSegments(cSegments, sSegments, 0.5);

        check(pointsEqual(atStart.get(0).p0, cSegments.get(0).p0), "Morph at alpha=0 matches source");
        check(pointsEqual(atEnd.get(1).p3, sSegments.get(1).p3), "Morph at alpha=1 matches target");
        Point2D expectedMid = new Point2D(
                0.5 * (cSegments.get(0).p3.x + sSegments.get(0).p3.x),
                0.5 * (cSegments.get(0).p3.y + sSegments.get(0).p3.y)
        );
        check(pointsEqual(atMid.get(0).p3, expectedMid), "Morph at alpha=0.5 averages control points");
    }

    private static void testLetterSOutlineClosureAndScanlineFill() {
        List<Point2D> outline = LetterSOutline.sampleOutline(0.1, 0, 0, 100);
        check(outline.size() > 16, "Letter S outline generates sampled points");
        check(pointsEqual(outline.get(0), outline.get(outline.size() - 1)),
                "Letter S outline forms a closed contour");

        V_RAM vram = new V_RAM(20, 20);
        vram.clear(0, 20, 0, 20, 255, 255, 255);
        Color fill = Color.RED;
        ScanlineFill.fillPolygon(List.of(
                new Point2D(4, 4),
                new Point2D(15, 4),
                new Point2D(15, 15),
                new Point2D(4, 15)
        ), fill, vram);
        check(vram.getPixel(10, 10) == fill.getRGB(), "ScanlineFill fills interior pixels");
        check(vram.getPixel(1, 1) == Color.WHITE.getRGB(), "ScanlineFill leaves exterior pixels untouched");
    }

    private static boolean pointsEqual(Point2D first, Point2D second) {
        return Math.abs(first.x - second.x) < 1e-12
                && Math.abs(first.y - second.y) < 1e-12;
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
