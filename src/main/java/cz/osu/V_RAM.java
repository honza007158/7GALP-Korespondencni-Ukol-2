package cz.osu;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class V_RAM {
    private final int width;
    private final int height;
    private final int[][] rawData;

    public V_RAM(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Raster dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        rawData = new int[height][width];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Color getColor(int x, int y) {
        checkCoordinates(x, y);
        return new Color(rawData[y][x]);
    }

    public int getPixel(int x, int y) {
        checkCoordinates(x, y);
        return rawData[y][x];
    }

    public void setPixel(int x, int y, int red, int green, int blue) {
        setPixel(x, y, 255 << 24 | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    public void setPixel(int x, int y, int rgb) {
        checkCoordinates(x, y);
        rawData[y][x] = rgb;
    }

    public void setPixel(int x, int y, Color color) {
        setPixel(x, y, color.getRGB());
    }

    public void clear(int yMin, int yMax, int xMin, int xMax, int red, int green, int blue) {
        if (yMin < 0 || yMax > height || yMin > yMax
                || xMin < 0 || xMax > width || xMin > xMax) {
            throw new IllegalArgumentException("Clear region is outside raster bounds");
        }

        int rgb = 255 << 24 | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
        for (int y = yMin; y < yMax; y++) {
            for (int x = xMin; x < xMax; x++) {
                rawData[y][x] = rgb;
            }
        }
    }

    public BufferedImage getImage() {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int[] rgbArray = new int[width * height];
        for (int y = 0; y < height; y++) {
            System.arraycopy(rawData[y], 0, rgbArray, y * width, width);
        }
        image.setRGB(0, 0, width, height, rgbArray, 0, width);
        return image;
    }

    public static V_RAM createFrom(BufferedImage sampleImage) {
        V_RAM export = new V_RAM(sampleImage.getWidth(), sampleImage.getHeight());
        for (int row = 0; row < export.height; row++) {
            for (int col = 0; col < export.width; col++) {
                export.rawData[row][col] = sampleImage.getRGB(col, row);
            }
        }
        return export;
    }

    private void checkCoordinates(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            throw new IllegalArgumentException("Pixel coordinates out of bounds");
        }
    }
}
