package com.mazerunner.game;

import com.mazerunner.game.cell.*;

/**
 * Orchestrates game state for one active play session.
 *
 * Responsibilities:
 *   - Owns the current Level and Player
 *   - Processes movement input
 *   - Handles key/door/exit interactions
 *   - Notifies a listener when interesting events happen
 */
public class GameEngine {

    public interface GameListener {
        void onKeyCollected(int totalKeys);
        void onDoorUnlocked();
        void onLevelComplete();
        void onGameFinished();  // beat the last level
    }

    private Level  level;
    private Player player;
    private final GameListener listener;

    public GameEngine(GameListener listener) {
        this.listener = listener;
    }

    /** Loads a level number and resets the player to the start position. */
    public void loadLevel(int levelNumber) {
        level  = new Level(levelNumber);
        Maze maze = level.getMaze();
        player = new Player(maze.getPlayerStartRow(), maze.getPlayerStartCol());
    }

    /** Restarts the current level from scratch. */
    public void restartLevel() {
        loadLevel(level.getNumber());
    }

    // -------------------------------------------------------------------------
    // Input handling
    // -------------------------------------------------------------------------

    public void moveUp()    { tryMove(player.getRow() - 1, player.getCol()); }
    public void moveDown()  { tryMove(player.getRow() + 1, player.getCol()); }
    public void moveLeft()  { tryMove(player.getRow(),     player.getCol() - 1); }
    public void moveRight() { tryMove(player.getRow(),     player.getCol() + 1); }

    private void tryMove(int newRow, int newCol) {
        Maze maze = level.getMaze();
        MazeCell target = maze.getCell(newRow, newCol);
        if (target == null) return;

        // Handle door: consume a key to unlock
        if (target instanceof DoorCell door && !door.isUnlocked()) {
            if (player.hasKey()) {
                player.useKey();
                door.unlock();
                listener.onDoorUnlocked();
            }
            return; // don't move onto locked door even if unlocked this frame
        }

        if (!target.isWalkable()) return;

        // Move the player
        player.moveTo(newRow, newCol);

        // Handle key pickup
        if (target instanceof KeyCell key && !key.isCollected()) {
            key.collect();
            player.addKey();
            listener.onKeyCollected(player.getKeys());
        }

        // Handle exit
        if (target instanceof ExitCell) {
            if (level.hasNext()) {
                listener.onLevelComplete();
            } else {
                listener.onGameFinished();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Getters (for rendering)
    // -------------------------------------------------------------------------

    public Level  getLevel()  { return level; }
    public Player getPlayer() { return player; }
}