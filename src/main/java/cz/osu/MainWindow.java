package cz.osu;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

public class MainWindow extends JPanel {
    private static final int CANVAS_WIDTH = 900;
    private static final int CANVAS_HEIGHT = 600;
    private static final int POINT_RADIUS = 5;

    private ImagePanel imagePanel;
    private JLabel infoLabel;
    private JSpinner stepSpinner;
    private ArrayList<Point2D> interpolationPoints;
    private V_RAM vram;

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

        JLabel stepLabel = new JLabel("Discretization step d:");
        stepLabel.setBounds(10, 10, 145, 30);
        add(stepLabel);

        stepSpinner = new JSpinner(new SpinnerNumberModel(0.01, 0.001, 1.0, 0.01));
        stepSpinner.setBounds(155, 10, 80, 30);
        add(stepSpinner);

        JButton drawButton = new JButton("Draw / Redraw");
        drawButton.setBounds(245, 10, 140, 30);
        drawButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                drawSpline();
            }
        });
        add(drawButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setBounds(395, 10, 90, 30);
        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent event) {
                clearCanvas();
            }
        });
        add(clearButton);

        infoLabel = new JLabel("Click the canvas to add interpolation points.");
        infoLabel.setBounds(10, 655, 900, 20);
        add(infoLabel);

        imagePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1) {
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

    private void drawSpline() {
        if (interpolationPoints.size() < 3) {
            infoLabel.setText("Add at least three points before drawing a spline.");
            return;
        }

        try {
            double step = ((Number) stepSpinner.getValue()).doubleValue();
            CubicSpline spline = new CubicSpline(interpolationPoints);
            ArrayList<Point2D> samples = new ArrayList<>(spline.sample(step));
            clearRaster();

            for (int i = 1; i < samples.size(); i++) {
                LineDrawing.drawLine(
                        samples.get(i - 1),
                        samples.get(i),
                        new Color(34, 91, 166),
                        vram
                );
            }
            drawInterpolationPoints();
            imagePanel.setImage(vram.getImage());
            infoLabel.setText("Spline drawn from " + interpolationPoints.size()
                    + " points (" + samples.size() + " samples).");
        } catch (IllegalArgumentException exception) {
            infoLabel.setText(exception.getMessage());
        }
    }

    private void renderInterpolationPoints() {
        clearRaster();
        drawInterpolationPoints();
        imagePanel.setImage(vram.getImage());
    }

    private void drawInterpolationPoints() {
        Color pointColor = new Color(190, 55, 45);
        for (Point2D point : interpolationPoints) {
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
