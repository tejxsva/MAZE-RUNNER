package com.mazerunner.game.cell;

import java.awt.*;

/** The exit tile. Reaching this completes the level. */
public class ExitCell extends MazeCell {

    private static final Color EXIT_COLOR   = new Color(80, 200, 120);
    private static final Color EXIT_BORDER  = new Color(40, 140, 80);
    private static final Color ARROW_COLOR  = new Color(255, 255, 255);

    public ExitCell(int row, int col) {
        super(row, col);
    }

    @Override
    public boolean isWalkable() { return true; }

    @Override
    public void draw(Graphics2D g, int x, int y, int size) {
        // Green background
        g.setColor(EXIT_COLOR);
        g.fillRect(x, y, size, size);
        g.setColor(EXIT_BORDER);
        g.drawRect(x, y, size, size);

        // Draw a small right-pointing arrow
        int cx = x + size / 2;
        int cy = y + size / 2;
        int aw = size / 3;
        int ah = size / 5;

        int[] xPoints = { cx - aw / 2, cx + aw / 2, cx + aw / 2, cx + aw, cx + aw / 2, cx + aw / 2, cx - aw / 2 };
        int[] yPoints = { cy - ah / 2, cy - ah / 2, cy - ah, cy, cy + ah, cy + ah / 2, cy + ah / 2 };

        g.setColor(ARROW_COLOR);
        g.fillPolygon(xPoints, yPoints, 7);
    }
}