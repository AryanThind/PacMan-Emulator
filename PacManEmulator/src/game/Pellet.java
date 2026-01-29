package game;

import java.awt.*;

import static game.PacmanGame.GRID_HEIGHT;
import static game.PacmanGame.GRID_WIDTH;

/**
 * Represents a small collectible dot within the maze.
 * Pellets can be eaten by Pac-Man and are removed once collected.
 *
 * @see game.GameObject
 */
public class Pellet extends GameObject {
    private boolean eaten = false;
    private static final int SIZE = 4;

    /**
     * Constructs a new pellet centered in the specified maze cell.
     *
     * @param row the row index of the pellet
     * @param col the column index of the pellet
     */
    public Pellet(int row, int col) {
        super(col * GRID_WIDTH + GRID_WIDTH / 2.0, row * GRID_HEIGHT + GRID_HEIGHT / 2.0);
    }

    /**
     * Checks if this pellet has been eaten.
     *
     * @return {@code true} if eaten, otherwise {@code false}
     */
    public boolean isEaten() { 
    	return eaten;
    }
    
    /**
     * Marks this pellet as eaten so it is no longer rendered or collidable.
     */
    public void eat() { 
    	eaten = true; 
    }

    
    @Override
    public void update() {
        // Pellets don't move
    }

    /**
     * Draws the pellet as a small yellow circle if it has not been eaten.
     *
     * @param g the Graphics object used to draw the pellet
     */
    @Override
    public void draw(Graphics g) {
        if (!eaten) {
            g.setColor(Color.YELLOW);
            g.fillOval((int)(position.x - SIZE / 2.0), (int)(position.y - SIZE / 2.0), SIZE, SIZE);
        }
    }

    /**
     * Represents a larger, power-up variant of the Pellet.
     * When eaten, it triggers Pacman’s powered state.
     */
    public static class PowerPellet extends Pellet {
        private static final int SIZE = 8;

        /**
         * Constructs a new power pellet centered in the given maze cell.
         *
         * @param row the row coordinate of the power pellet
         * @param col the column coordinate of the power pellet
         */
        public PowerPellet(int row, int col) {
            super(row, col);
        }

        /**
         * Draws the power pellet as a larger white circle.
         *
         * @param g the Graphics object used to draw the power pellet
         */
        @Override
        public void draw(Graphics g) {
            if (!isEaten()) {
                g.setColor(Color.WHITE);
                g.fillOval((int)(position.x - SIZE / 2.0), (int)(position.y - SIZE / 2.0), SIZE, SIZE);
            }
        }
    }
}