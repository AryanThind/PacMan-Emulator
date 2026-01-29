package game;

/**
 * Represents the four cardinal directions used by Pacman and ghosts.
 * Each direction has an associated rotation angle and a unit movement vector.
 *
 * <p>Directions are used for movement, rotation, and AI logic within the maze.</p>
 *
 * @see game.Point
 */
public enum Direction {
	UP(90, Point.UP),
	DOWN(270, Point.DOWN),
	LEFT(180, Point.LEFT),
	RIGHT(0, Point.RIGHT);

	public final int angle;
	public final Point point;

	/**
     * Constructs a Direction enum constant with a given angle and movement vector.
     *
     * @param angle the rotation angle in degrees associated with this direction
     * @param point the unit movement vector for this direction
     */
	Direction(int angle, Point point) {
		this.angle = angle;
		this.point = point;
	}
}
