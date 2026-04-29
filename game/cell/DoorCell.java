package com.mazerunner.game.cell;

import java.awt.*;

/**
 * A locked door. Blocks movement until the player has at least one key.
 * Once unlocked it becomes walkable and draws as an open doorway.
 */
public class DoorCell extends MazeCell {

    private static final Color DOOR_LOCKED   = new Color(160, 100, 40);
    private static final Color DOOR_UNLOCKED = new Color(200, 170, 120);
    private static final Color FLOOR_COLOR   = new Color(230, 225, 210);
    private static final Color KNOB_COLOR    = new Color(220, 180, 60);

    private boolean unlocked = false;

    public DoorCell(int row, int col) {
        super(row, col);
    }

    public boolean isUnlocked() { return unlocked; }

    public void unlock() { unlocked = true; }

    @Override
    public boolean isWalkable() { return unlocked; }

    @Override
    public void draw(Graphics2D g, int x, int y, int size) {
        if (unlocked) {
            // Draw as open path
            g.setColor(FLOOR_COLOR);
            g.fillRect(x, y, size, size);
            g.setColor(DOOR_UNLOCKED);
            g.drawRect(x + 2, y + 2, size - 4, size - 4);
        } else {
            // Draw closed door
            g.setColor(DOOR_LOCKED);
            g.fillRect(x, y, size, size);
            // Door knob
            int knobSize = Math.max(3, size / 6);
            g.setColor(KNOB_COLOR);
            g.fillOval(x + size - size / 4 - knobSize / 2,
                       y + size / 2 - knobSize / 2,
                       knobSize, knobSize);
            // Door outline
            g.setColor(new Color(100, 60, 20));
            g.drawRect(x + 1, y + 1, size - 2, size - 2);
        }
    }
}