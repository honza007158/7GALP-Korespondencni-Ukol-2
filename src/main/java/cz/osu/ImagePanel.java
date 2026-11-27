package cz.osu;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

public class ImagePanel extends JPanel {
    private BufferedImage image;

    public ImagePanel() {
        setOpaque(true);
        setBackground(Color.WHITE);
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (image == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        double ratioX = 1.0 * getWidth() / image.getWidth();
        double ratioY = 1.0 * getHeight() / image.getHeight();
        double ratio = Math.min(ratioX, ratioY);
        int width = (int) (image.getWidth() * ratio);
        int height = (int) (image.getHeight() * ratio);

        graphics.drawImage(
                image,
                (getWidth() - width) / 2,
                (getHeight() - height) / 2,
                width,
                height,
                Color.WHITE,
                null
        );
    }
}
