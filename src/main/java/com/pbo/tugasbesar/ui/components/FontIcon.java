package com.pbo.tugasbesar.ui.components;

import javax.swing.*;
import java.awt.*;

public class FontIcon implements Icon {
    private final String text;
    private final Font font;
    private final Color color;
    private final int width;
    private final int height;

    public FontIcon(String text, Font font, Color color, int size) {
        this.text = text;
        this.font = font;
        this.color = color;
        this.width = size;
        this.height = size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setFont(font);
        g2d.setColor(color);

        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (width - fm.stringWidth(text)) / 2;
        int textY = y + ((height - fm.getHeight()) / 2) + fm.getAscent();

        g2d.drawString(text, textX, textY);
        g2d.dispose();
    }

    @Override
    public int getIconWidth() { return width; }

    @Override
    public int getIconHeight() { return height; }
}
