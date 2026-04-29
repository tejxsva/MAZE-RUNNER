package com.mazerunner.game.cell;

import java.awt.*;

/**
 * A tile containing a key the player can pick up.
 * Once collected, it becomes a plain path cell visually.
 */
public class KeyCell extends MazeCell {

    private static final Color FLOOR_COLOR = new Color(230, 225, 210);
    private static final Color KEY_COLOR   = new Color(255, 200, 50);
    private static final Color KEY_OUTLINE = new Color(180, 130, 20);

    private boolean collected = false;

    public KeyCell(int row, int col) {
        super(row, col);
    }

    public boolean isCollected() { return collected; }

    public void collect() { collected = true; }

    @Override
    public boolean isWalkable() { return true; }

    @Override
    public void draw(Graphics2D g, int x, int y, int size) {
        // Always draw floor background
        g.setColor(FLOOR_COLOR);
        g.fillRect(x, y, size, size);

        if (!collected) {
            // Draw a simple key icon: circle head + rectangle body
            int pad = size / 5;
            int headR = size / 4;
            int headX = x + pad + headR / 2;
            int headY = y + size / 2 - headR;

            g.setColor(KEY_COLOR);
            g.fillOval(headX, headY, headR * 2, headR * 2);
            g.fillRect(headX + headR * 2, y + size / 2 - headR / 2, size / 3, headR);

            g.setColor(KEY_OUTLINE);
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval(headX, headY, headR * 2, headR * 2);
            g.drawRect(headX + headR * 2, y + size / 2 - headR / 2, size / 3, headR);
            g.setStroke(new BasicStroke(1f));
        }
    }
}