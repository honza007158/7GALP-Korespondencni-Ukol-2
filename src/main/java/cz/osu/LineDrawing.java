package cz.osu;

import java.awt.Color;
import java.awt.Point;

public class LineDrawing {
    private LineDrawing() {
    }

    public static void drawLine(Point2D start, Point2D end, Color color, V_RAM vram) {
        drawLine(start.getIntPoint(), end.getIntPoint(), color, vram);
    }

    public static void drawLine(Point start, Point end, Color color, V_RAM vram) {
        int x0 = start.x;
        int y0 = start.y;
        int x1 = end.x;
        int y1 = end.y;

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int error = dx - dy;

        while (true) {
            if (x0 >= 0 && x0 < vram.getWidth() && y0 >= 0 && y0 < vram.getHeight()) {
                vram.setPixel(x0, y0, color);
            }
            if (x0 == x1 && y0 == y1) {
                break;
            }

            int doubledError = 2 * error;
            if (doubledError > -dy) {
                error -= dy;
                x0 += sx;
            }
            if (doubledError < dx) {
                error += dx;
                y0 += sy;
            }
        }
    }
}
