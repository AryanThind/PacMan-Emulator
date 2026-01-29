package game;

/**
 * Represents an object that can be checked for collisions at a pixel level.
 * <p>
 * Classes that implement this interface must define how to determine whether 
 * a collision would occur at a specific position in the game grid.
 * </p>
 *
 * @see game.GameObject
 */
public interface Collidable {
	/**
     * Determines whether a collision would occur at the specified pixel coordinates.
     *
     * @param x the x-coordinate (in pixels) to test for a collision
     * @param y the y-coordinate (in pixels) to test for a collision
     * @return true if a collision would occur at the given coordinates, false otherwise
     */
	boolean willCollidePixel(double x, double y);
}
