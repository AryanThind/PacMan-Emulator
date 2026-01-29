package game;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static game.PacmanGame.GRID_HEIGHT;
import static game.PacmanGame.GRID_WIDTH;

/**
 * Represents an autonomous ghost enemy that moves through the maze.
 * 
 * <p>Ghosts roam randomly but avoid reversing direction unnecessarily.
 * They can be activated after a delay, at which point they begin movement.</p>
 * 
 * @see game.GameObject
 * @see game.Direction
 */
public class Ghost extends GameObject implements Collidable{
    private Direction direction;
    private final int[][] maze;
    private double posX;
    private double posY;
    private final Color color;
    private final Random random = new Random();

    private boolean active = false;
    private Pacman target; 

    public static final double WIDTH = 16;
    public static final double HEIGHT = 16;
    public static final double SPEED = 2.0;

    // chance to turn randomly each update tick (at intersections)
    private static final double TURN_PROB = 0.06;
    
    private boolean dead = false;
    
    /**
     * Constructs a new ghost with the given starting position and color.
     *
     * @param startRow the row coordinate of the ghost’s starting cell
     * @param startCol the column coordinate of the ghost’s starting cell
     * @param maze the maze used for collision and pathfinding
     * @param color the display color of the ghost
     */
    public Ghost(int startRow, int startCol, int[][] maze, Color color) {
        super(startCol * GRID_WIDTH + GRID_WIDTH / 2.0, startRow * GRID_HEIGHT + GRID_HEIGHT / 2.0);
        this.maze = maze;
        this.posX = position.x;
        this.posY = position.y;
        this.direction = Direction.UP;
        this.color = color;
    }

    /**
     * Activates or deactivates the ghost.
     * When inactive, ghosts remain stationary inside the spawn box.
     *
     * @param active the value that decides whether or not the ghosts are active
     */
    public void setActive(boolean active) { 
    	this.active = active; 
    }

    /**
     * Sets a target Pacman object that the ghost may follow.
     * Currently used for AI targeting or chasing.
     *
     * @param target the Pacman instance to target
     */
    public void setTarget(Pacman target) { 
    	this.target = target;
    } // ignored for random roaming

    
    /**
     * Updates the ghost’s direction and position each frame.
     * Handles random turns at intersections and wall collisions.
     */
    @Override
    public void update() {
        if (!active) return;

        // Directions you could go without colliding (from current position)
        List<Direction> options = availableDirections();

        // If current direction is blocked or we feel like turning at an intersection, pick a new one
        boolean blockedAhead = willCollidePixel(posX + direction.point.x * SPEED,
                                                posY + direction.point.y * SPEED);

        if (blockedAhead || shouldTurn(options)) {
            // Prefer not to reverse if there is an alternative
            Direction opposite = oppositeOf(direction);
            List<Direction> candidates = new ArrayList<>();
            for (Direction d : options) {
                if (options.size() > 1 && d == opposite) continue;
                candidates.add(d);
            }
            if (!candidates.isEmpty()) {
                direction = candidates.get(random.nextInt(candidates.size()));
            } else if (!options.isEmpty()) {
                direction = options.get(random.nextInt(options.size()));
            }
        }

        // Move if the next step is free (no wall phasing)
        double nextX = posX + direction.point.x * SPEED;
        double nextY = posY + direction.point.y * SPEED;
        
        if (!willCollidePixel(nextX, nextY)) {
            posX = nextX;
            posY = nextY;
        } 
        else {
            // If somehow blocked, try a different random valid direction
            for (Direction d : Direction.values()) {
                double testX = posX + d.point.x * SPEED;
                double testY = posY + d.point.y * SPEED;
                if (!willCollidePixel(testX, testY)) {
                    direction = d;
                    posX = testX;
                    posY = testY;
                    break;
                }
            }
        }

        position = new Point(posX, posY);
    }

    /**
     * Determines whether the ghost should turn at its current location.
     *
     * <p>The ghost decides to turn under two conditions:
     * <ul>
     *   <li>There are two or more possible directions, and a random chance occurs (defined by {@code TURN_PROB}).</li>
     *   <li>The current direction is no longer valid (e.g., a wall is blocking the path).</li>
     * </ul>
     * This creates semi-random but natural movement patterns for the ghost.</p>
     *
     * @param options a list of available movement directions that are not blocked by walls
     * @return true if the ghost should turn, false otherwise
     */
    private boolean shouldTurn(List<Direction> options) {
        // Turn if multiple options exist AND random chance hits
        if (options.size() >= 2 && random.nextDouble() < TURN_PROB) return true;
        // Also turn if current direction isn’t in options (i.e., blocked)
        return !options.contains(direction);
    }

    /**
     * Calculates all available movement directions from the ghost’s current position.
     *
     * <p>This method tests each of the four cardinal directions (up, down, left, right)
     * to determine which directions are open and free of wall collisions.</p>
     *
     * @return a list of Direction values representing valid movement directions
     */
    private List<Direction> availableDirections() {
        List<Direction> list = new ArrayList<>();
        for (Direction d : Direction.values()) {
            double testX = posX + d.point.x * SPEED;
            double testY = posY + d.point.y * SPEED;
            if (!willCollidePixel(testX, testY)) list.add(d);
        }
        return list;
    }

    /**
     * Returns the opposite direction of a given movement direction.
     *
     * <p>For example, UP returns DOWN, and LEFT returns RIGHT.
     * This is primarily used to prevent ghosts from reversing direction unnecessarily.</p>
     *
     * @param d the current Direction
     * @return the opposite Direction of d
     */
    private Direction oppositeOf(Direction d) {
        return switch (d) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    /**
     * Checks whether moving to a specified pixel position would cause a wall collision.
     *
     * <p>The method samples the four corners of the ghost’s bounding box
     * to ensure the entire sprite can move freely without intersecting walls.</p>
     *
     * @param x the target x-coordinate (in pixels)
     * @param y the target y-coordinate (in pixels)
     * @return true if the position would collide with a wall or is out of bounds,
     *         false otherwise
     */
    public boolean willCollidePixel(double x, double y) {
        double halfSize = WIDTH / 2.0;
        double margin = 0.5;
        double[][] corners = {
                {x - halfSize + margin, y - halfSize + margin},
                {x + halfSize - margin, y - halfSize + margin},
                {x - halfSize + margin, y + halfSize - margin},
                {x + halfSize - margin, y + halfSize - margin}
        };

        for (double[] c : corners) {
            int col = (int) (c[0] / GRID_WIDTH);
            int row = (int) (c[1] / GRID_HEIGHT);

            if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length) return true;
            if (maze[row][col] == 1) return true; // wall
        }
        return false;
    }
    
    /**
     * Returns whether this ghost has been marked as dead (e.g., eaten by Pacman).
     *
     * @return true if the ghost is dead, false otherwise
     */
    public boolean isDead() {
        return dead;
    }

    /**
     * Marks the ghost as dead, indicating it has been eaten by Pacman
     * and should be removed from the game world.
     */
    public void die() {
        dead = true;
    }
    
    /**
     * Draws the ghost as a filled oval in its unique color.
     *
     * @param brush the Graphics object used to draw the ghost
     */
    @Override
    public void draw(Graphics brush) {
        brush.setColor(color);
        brush.fillOval(
                (int) (position.x - WIDTH / 2),
                (int) (position.y - HEIGHT / 2),
                (int) WIDTH,
                (int) HEIGHT
        );
    }
}
