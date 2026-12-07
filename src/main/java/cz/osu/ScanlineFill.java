package cz.osu;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Scanline polygon fill (even-odd rule) operating directly on V_RAM.
 */
public final class ScanlineFill {
    private ScanlineFill() {
    }

    public static void fillPolygon(List<Point2D> polygon, Color color, V_RAM vram) {
        if (polygon.size() < 3) {
            return;
        }

        double minY = Double.POSITIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        for (Point2D p : polygon) {
            if (p.y < minY) {
                minY = p.y;
            }
            if (p.y > maxY) {
                maxY = p.y;
            }
        }

        int startY = Math.max(0, (int) Math.floor(minY));
        int endY = Math.min(vram.getHeight() - 1, (int) Math.ceil(maxY));
        int width = vram.getWidth();
        List<Double> intersections = new ArrayList<>();

        for (int y = startY; y <= endY; y++) {
            double scanY = y + 0.5;
            intersections.clear();

            for (int i = 0; i < polygon.size(); i++) {
                Point2D a = polygon.get(i);
                Point2D b = polygon.get((i + 1) % polygon.size());
                if ((a.y <= scanY && b.y > scanY) || (b.y <= scanY && a.y > scanY)) {
                    double x = a.x + (scanY - a.y) * (b.x - a.x) / (b.y - a.y);
                    intersections.add(x);
                }
            }

            Collections.sort(intersections);
            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int xStart = Math.max(0, (int) Math.ceil(intersections.get(i) - 0.5));
                int xEnd = Math.min(width - 1, (int) Math.floor(intersections.get(i + 1) - 0.5));
                for (int x = xStart; x <= xEnd; x++) {
                    vram.setPixel(x, y, color);
                }
            }
        }
    }
}
