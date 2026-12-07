package cz.osu;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

public class MainWindow extends JPanel {
    private static final int CANVAS_WIDTH = 900;
    private static final int CANVAS_HEIGHT = 600;
    private static final int POINT_RADIUS = 5;

    private enum Mode {
        SPLINE_BASIC("Spline (Basic)"),
        LETTER_S("Letter S (Ext. 1)"),
        MORPH_C_TO_S("Morph C -> S (Ext. 2)"),
        CIRCLE_DEGREE_4("Degree-4 Circle (Ext. 3)");

        private final String label;

        Mode(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private ImagePanel imagePanel;
    private JLabel infoLabel;
    private JSpinner stepSpinner;
    private JComboBox<Mode> modeComboBox;
    private JCheckBox fillLetterCheckBox;
    private JButton morphPlayPauseButton;
    private JButton morphResetButton;
    private JButton clearButton;

    private ArrayList<Point2D> interpolationPoints;
    private V_RAM vram;

    private Timer morphTimer;
    private double morphAlpha = 0.0;
    private int morphDirection = 1;
    private CircleApproximation.Result cachedCircleResult;

    public MainWindow() {
        initialize();
    }

    private void initialize() {
        setLayout(null);
        setPreferredSize(new Dimension(920, 680));
        setFocusable(true);

        vram = new V_RAM(CANVAS_WIDTH, CANVAS_HEIGHT);
        interpolationPoints = new ArrayList<>();
        clearRaster();

        imagePanel = new ImagePanel();
        imagePanel.setBounds(10, 50, CANVAS_WIDTH, CANVAS_HEIGHT);
        imagePanel.setImage(vram.getImage());
        add(imagePanel);

        modeComboBox = new JComboBox<>(Mode.values());
        modeComboBox.setBounds(10, 10, 175, 30);
        modeComboBox.addActionListener(e -> onModeChanged());
        add(modeComboBox);

        JLabel stepLabel = new JLabel("Step d:");
        stepLabel.setBounds(195, 10, 50, 30);
        add(stepLabel);

        stepSpinner = new JSpinner(new SpinnerNumberModel(0.01, 0.001, 1.0, 0.01));
        stepSpinner.setBounds(245, 10, 75, 30);
        add(stepSpinner);

        JButton drawButton = new JButton("Draw / Redraw");
        drawButton.setBounds(330, 10, 130, 30);
        drawButton.addActionListener(e -> drawCurrentMode());
        add(drawButton);

        clearButton = new JButton("Clear");
        clearButton.setBounds(470, 10, 80, 30);
        clearButton.addActionListener(e -> clearCanvas());
        add(clearButton);

        fillLetterCheckBox = new JCheckBox("Fill interior", true);
        fillLetterCheckBox.setBounds(560, 10, 110, 30);
        fillLetterCheckBox.addActionListener(e -> drawCurrentMode());
        fillLetterCheckBox.setVisible(false);
        add(fillLetterCheckBox);

        morphPlayPauseButton = new JButton("Play");
        morphPlayPauseButton.setBounds(560, 10, 85, 30);
        morphPlayPauseButton.addActionListener(e -> toggleMorphAnimation());
        morphPlayPauseButton.setVisible(false);
        add(morphPlayPauseButton);

        morphResetButton = new JButton("Reset");
        morphResetButton.setBounds(655, 10, 80, 30);
        morphResetButton.addActionListener(e -> resetMorphAnimation());
        morphResetButton.setVisible(false);
        add(morphResetButton);

        infoLabel = new JLabel("Click the canvas to add interpolation points.");
        infoLabel.setBounds(10, 655, 900, 20);
        add(infoLabel);

        morphTimer = new Timer(16, e -> stepMorphAnimation());

        imagePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (modeComboBox.getSelectedItem() != Mode.SPLINE_BASIC
                        || event.getButton() != MouseEvent.BUTTON1) {
                    return;
                }

                interpolationPoints.add(new Point2D(event.getX(), event.getY()));
                renderInterpolationPoints();
                updatePointStatus();
            }
        });

        JFrame frame = new JFrame("Cubic Bezier Spline");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getContentPane().add(this);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void onModeChanged() {
        stopMorphTimer();
        Mode mode = (Mode) modeComboBox.getSelectedItem();
        clearButton.setVisible(mode == Mode.SPLINE_BASIC);
        fillLetterCheckBox.setVisible(mode == Mode.LETTER_S);
        morphPlayPauseButton.setVisible(mode == Mode.MORPH_C_TO_S);
        morphResetButton.setVisible(mode == Mode.MORPH_C_TO_S);

        if (mode == Mode.SPLINE_BASIC) {
            renderInterpolationPoints();
            updatePointStatus();
        } else {
            drawCurrentMode();
        }
    }

    private void drawCurrentMode() {
        Mode mode = (Mode) modeComboBox.getSelectedItem();
        if (mode == null) {
            return;
        }
        switch (mode) {
            case SPLINE_BASIC -> drawSpline();
            case LETTER_S -> drawLetterS();
            case MORPH_C_TO_S -> drawMorphFrame();
            case CIRCLE_DEGREE_4 -> drawDegree4Circle();
        }
    }

    private void drawSpline() {
        if (interpolationPoints.size() < 3) {
            infoLabel.setText("Add at least three points before drawing a spline.");
            return;
        }

        try {
            double step = getStep();
            CubicSpline spline = new CubicSpline(interpolationPoints);
            List<Point2D> samples = spline.sample(step);
            clearRaster();

            drawPolyline(samples, new Color(34, 91, 166));
            drawPointMarkers(interpolationPoints, new Color(190, 55, 45));
            imagePanel.setImage(vram.getImage());
            infoLabel.setText("Spline drawn from " + interpolationPoints.size()
                    + " points (" + samples.size() + " samples).");
        } catch (IllegalArgumentException exception) {
            infoLabel.setText(exception.getMessage());
        }
    }

    private void drawLetterS() {
        try {
            double step = getStep();
            double scale = 500.0;
            double offsetX = (CANVAS_WIDTH - scale) / 2.0;
            double offsetY = (CANVAS_HEIGHT - scale) / 2.0;
            List<Point2D> outline = LetterSOutline.sampleOutline(step, offsetX, offsetY, scale);

            clearRaster();
            if (fillLetterCheckBox.isSelected()) {
                ScanlineFill.fillPolygon(outline, new Color(45, 70, 110), vram);
            }
            drawPolyline(outline, new Color(20, 35, 65));
            imagePanel.setImage(vram.getImage());
            infoLabel.setText("Letter S outline drawn (" + outline.size() + " samples).");
        } catch (IllegalArgumentException exception) {
            infoLabel.setText(exception.getMessage());
        }
    }

    private void drawMorphFrame() {
        try {
            double step = getStep();
            List<BezierCurve> from = BezierMorpher.letterCSegments();
            List<BezierCurve> to = BezierMorpher.letterSSegments();
            List<BezierCurve> morphed = BezierMorpher.interpolateSegments(from, to, morphAlpha);

            double scale = 480.0;
            double offsetX = (CANVAS_WIDTH - scale) / 2.0;
            double offsetY = (CANVAS_HEIGHT - scale) / 2.0;

            clearRaster();
            Color curveColor = new Color(34, 91, 166);
            int intervals = (int) Math.ceil(1.0 / step);
            for (BezierCurve segment : morphed) {
                List<Point2D> pts = new ArrayList<>(intervals + 1);
                for (int i = 0; i < intervals; i++) {
                    double t = i * step;
                    if (t < 1.0) {
                        Point2D p = segment.getPoint(t);
                        pts.add(new Point2D(offsetX + p.x * scale, offsetY + p.y * scale));
                    }
                }
                Point2D end = segment.getPoint(1.0);
                pts.add(new Point2D(offsetX + end.x * scale, offsetY + end.y * scale));
                drawPolyline(pts, curveColor);
            }
            imagePanel.setImage(vram.getImage());
            infoLabel.setText(String.format(Locale.US, "Morph C -> S: alpha = %.2f", morphAlpha));
        } catch (IllegalArgumentException exception) {
            stopMorphTimer();
            infoLabel.setText(exception.getMessage());
        }
    }

    private void toggleMorphAnimation() {
        if (morphTimer.isRunning()) {
            stopMorphTimer();
        } else {
            morphTimer.start();
            morphPlayPauseButton.setText("Pause");
        }
    }

    private void resetMorphAnimation() {
        stopMorphTimer();
        morphAlpha = 0.0;
        morphDirection = 1;
        drawMorphFrame();
    }

    private void stepMorphAnimation() {
        morphAlpha += morphDirection * 0.015;
        if (morphAlpha >= 1.0) {
            morphAlpha = 1.0;
            morphDirection = -1;
        } else if (morphAlpha <= 0.0) {
            morphAlpha = 0.0;
            morphDirection = 1;
        }
        drawMorphFrame();
    }

    private void stopMorphTimer() {
        if (morphTimer != null && morphTimer.isRunning()) {
            morphTimer.stop();
        }
        if (morphPlayPauseButton != null) {
            morphPlayPauseButton.setText("Play");
        }
    }

    private void drawDegree4Circle() {
        try {
            double step = getStep();
            if (cachedCircleResult == null) {
                cachedCircleResult = CircleApproximation.findOptimal();
            }
            CircleApproximation.Result result = cachedCircleResult;

            double scale = 95.0;
            double centerX = CANVAS_WIDTH / 2.0;
            double centerY = 470.0;

            clearRaster();

            // Reference axes.
            Color axisColor = new Color(220, 220, 220);
            LineDrawing.drawLine(new Point2D(0, centerY), new Point2D(CANVAS_WIDTH - 1, centerY), axisColor, vram);
            LineDrawing.drawLine(new Point2D(centerX, 0), new Point2D(centerX, CANVAS_HEIGHT - 1), axisColor, vram);

            // Reference unit circle x^2 + y^2 = 1.
            List<Point2D> circlePoints = new ArrayList<>(181);
            for (int i = 0; i <= 180; i++) {
                double angle = 2.0 * Math.PI * i / 180.0;
                circlePoints.add(toCanvas(Math.cos(angle), Math.sin(angle), centerX, centerY, scale));
            }
            drawPolyline(circlePoints, new Color(46, 160, 67));

            // Control polygon and degree-4 Bezier curve.
            List<Point2D> canvasControls = new ArrayList<>();
            for (Point2D cp : result.curve().controlPoints()) {
                canvasControls.add(toCanvas(cp.x, cp.y, centerX, centerY, scale));
            }
            drawPolyline(canvasControls, new Color(180, 180, 180));

            List<Point2D> curveSamples = result.curve().sample(step);
            List<Point2D> canvasCurve = new ArrayList<>(curveSamples.size());
            for (Point2D p : curveSamples) {
                canvasCurve.add(toCanvas(p.x, p.y, centerX, centerY, scale));
            }
            drawPolyline(canvasCurve, new Color(34, 91, 166));
            drawPointMarkers(canvasControls, new Color(190, 55, 45));

            imagePanel.setImage(vram.getImage());
            infoLabel.setText(String.format(
                    Locale.US,
                    "Degree-4 circle approx: xi = %.5f, upsilon = %.5f, max radial error = %.5f, RMS = %.5f",
                    result.xi(),
                    result.upsilon(),
                    result.maxRadialError(),
                    result.rmsRadialError()
            ));
        } catch (IllegalArgumentException exception) {
            infoLabel.setText(exception.getMessage());
        }
    }

    private static Point2D toCanvas(double x, double y, double centerX, double centerY, double scale) {
        return new Point2D(centerX + x * scale, centerY - y * scale);
    }

    private double getStep() {
        return ((Number) stepSpinner.getValue()).doubleValue();
    }

    private void drawPolyline(List<Point2D> points, Color color) {
        for (int i = 1; i < points.size(); i++) {
            LineDrawing.drawLine(points.get(i - 1), points.get(i), color, vram);
        }
    }

    private void renderInterpolationPoints() {
        clearRaster();
        drawPointMarkers(interpolationPoints, new Color(190, 55, 45));
        imagePanel.setImage(vram.getImage());
    }

    private void drawPointMarkers(List<Point2D> points, Color pointColor) {
        for (Point2D point : points) {
            int centerX = point.getIntPoint().x;
            int centerY = point.getIntPoint().y;
            for (int y = -POINT_RADIUS; y <= POINT_RADIUS; y++) {
                for (int x = -POINT_RADIUS; x <= POINT_RADIUS; x++) {
                    if (x * x + y * y <= POINT_RADIUS * POINT_RADIUS) {
                        int pixelX = centerX + x;
                        int pixelY = centerY + y;
                        if (pixelX >= 0 && pixelX < vram.getWidth()
                                && pixelY >= 0 && pixelY < vram.getHeight()) {
                            vram.setPixel(pixelX, pixelY, pointColor);
                        }
                    }
                }
            }
        }
    }

    private void clearCanvas() {
        interpolationPoints.clear();
        clearRaster();
        imagePanel.setImage(vram.getImage());
        infoLabel.setText("Canvas cleared. Click to add interpolation points.");
    }

    private void clearRaster() {
        vram.clear(0, CANVAS_HEIGHT, 0, CANVAS_WIDTH, 255, 255, 255);
    }

    private void updatePointStatus() {
        int pointCount = interpolationPoints.size();
        infoLabel.setText(pointCount < 3
                ? "Point added. Add " + (3 - pointCount) + " more to draw a spline."
                : pointCount + " points. Press Draw / Redraw to update the spline.");
    }
}
