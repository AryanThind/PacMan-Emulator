package game;

import java.awt.*;

import static game.PacmanGame.GRID_HEIGHT;
import static game.PacmanGame.GRID_WIDTH;

/**
 * Represents the Pacman character controlled by the player.
 * Handles movement, rendering, collisions, and power-up state.
 * 
 * <p>Pacman moves in one of four cardinal directions and can
 * queue a direction change that will occur at the next available
 * intersection. Pacman may also enter a powered state temporarily,
 * allowing for different game interactions.</p>
 * 
 * @see game.GameObject
 * @see game.Pellet
 * @see game.Direction
 */

public class Pacman extends GameObject implements Collidable {
	private Direction direction = Direction.RIGHT;
	private Direction queuedDirection = null;
	public static final double WIDTH = 16;
	public static final double HEIGHT = 16;
	public static final double NORMAL_SPEED = 1.0;
	public static final double POWERED_SPEED = 1.5;

	private double speed = NORMAL_SPEED;
	private boolean powered = false;
	private int powerTimer = 0;
	private static final int POWER_DURATION = 400;

	private double posX;
	private double posY;

	private final int[][] maze;

	/**
     * Creates a new Pacman object centered in the specified grid cell.
     *
     * @param startRow the initial row of Pacman in the maze
     * @param startCol the initial column of Pacman in the maze
     * @param maze the 2D maze grid used for collision detection
     */
	public Pacman(int startRow, int startCol, int[][] maze) {
		super(startCol * GRID_WIDTH + GRID_WIDTH / 2.0, startRow * GRID_HEIGHT + GRID_HEIGHT / 2.0);
		this.maze = maze;
		this.posX = position.x;
		this.posY = position.y;
	}

	/**
	 * Calculates the angle of the start of the arc representing pacman's body
	 */
	private double getArcStartAngle() {
		return 22.5 * Math.sin(PacmanGame.getFrameCount() / 10d) + 22.5;
	}

	/**
	 * Calculates the angle of Pacman's arc.
	 * i.e. the angle from the top of his mouth, all the way around to the bottom of his mouth.
	 */
	private double getArcLength() {
		return 360 - 2 * getArcStartAngle();
	}

	/**
	 * Draws Pacman to the screen as a yellow arc that visually "opens and closes"
     * to simulate a mouth animation.
	 *
	 * @param brush the Graphics object used to draw
	 */
	@Override
	public void draw(Graphics brush) {
		if (powered) {
			brush.setColor(new Color(0xFFCC00));
		} else {
			brush.setColor(new Color(0xFFFF00));
		}

		brush.fillArc(
				(int) (position.x - WIDTH / 2),
				(int) (position.y - HEIGHT / 2),
				(int) WIDTH,
				(int) HEIGHT,
				(int) getArcStartAngle() + direction.angle,
				(int) getArcLength()
		);
	}

	/**
	 * Updates Pacman’s position, direction, and power-up timer each frame.
     * Handles keyboard input, queued turns, and wall collisions.
	 */
	@Override
	public void update() {
		if (powered) {
			powerTimer--;
			if (powerTimer <= 0) {
				powered = false;
				speed = NORMAL_SPEED;
			}
		}

		switch (PacmanGame.getLastKeyPressed()) {
			case 'w' -> queuedDirection = Direction.UP;
			case 'a' -> queuedDirection = Direction.LEFT;
			case 's' -> queuedDirection = Direction.DOWN;
			case 'd' -> queuedDirection = Direction.RIGHT;
		}

		double cellCenterX = Math.floor(posX / GRID_WIDTH) * GRID_WIDTH + GRID_WIDTH / 2.0;
		double cellCenterY = Math.floor(posY / GRID_HEIGHT) * GRID_HEIGHT + GRID_HEIGHT / 2.0;
		final double tolerance = 2.0;

		if (queuedDirection != null && Math.abs(posX - cellCenterX) <= tolerance && Math.abs(posY - cellCenterY) <= tolerance) {
			double testX = posX + queuedDirection.point.x * speed;
			double testY = posY + queuedDirection.point.y * speed;
			if (!willCollidePixel(testX, testY)) {
				direction = queuedDirection;
				queuedDirection = null;
			}
		}

		double nextX = posX + direction.point.x * speed;
		double nextY = posY + direction.point.y * speed;

		if (!willCollidePixel(nextX, nextY)) {
			posX = nextX;
			posY = nextY;
		} else {
			posX = Math.round(posX);
			posY = Math.round(posY);
		}

		position = new Point(posX, posY);
	}

	/**
	 * Calculates whether or not Pacman will collide with a given pixel.
	 * 
	 * @param x the target x-coordinate (in pixels)
	 * @param y the target y-coordinate (in pixels)
	 * @return true if Pacman collides with pixel, false otherwise
	 */
	public boolean willCollidePixel(double x, double y) {
		double halfSize = WIDTH / 2.0;
		double margin = 0.5;

		double[][] corners = {
				{ x - halfSize + margin, y - halfSize + margin },
				{ x + halfSize - margin, y - halfSize + margin },
				{ x - halfSize + margin, y + halfSize - margin },
				{ x + halfSize - margin, y + halfSize - margin }
		};

		for (double[] c : corners) {
			int col = (int) (c[0] / GRID_WIDTH);
			int row = (int) (c[1] / GRID_HEIGHT);

			if (row < 0 || col < 0 || row >= maze.length || col >= maze[0].length)
				return true;
			if (maze[row][col] == 1)
				return true;
		}
		return false;
	}

	/**
     * Sets Pacman’s movement direction.
     *
     * @param dir the new direction for Pacman to move towards
     */
	public void setDirection(Direction dir) {
		this.direction = dir;
	}

	/**
     * Checks if Pacman is colliding with a given Pellet.
     *
     * @param pellet the pellet to check collision against
     * @return true if Pacman overlaps the pellet, false otherwise
     * @see game.Pellet
     */
	public boolean collidesWith(Pellet pellet) {
		Point pelletPos = pellet.getPosition();
		double dx = position.x - pelletPos.x;
		double dy = position.y - pelletPos.y;
		double distance = Math.sqrt(dx * dx + dy * dy);
		double collisionDistance = (WIDTH / 2.0) + 2.0;

		return distance < collisionDistance;
	}

	/**
	 * Sets Pacman to power-up state and related fields to true
	 */
	public void powerUp() {
		powered = true;
		speed = POWERED_SPEED;
		powerTimer = POWER_DURATION;
	}

	/**
     * Returns whether Pacman is currently in a powered state.
     *
     * @return true if powered-up, false otherwise
     */
	public boolean isPowered() {
		return powered;
	}
}