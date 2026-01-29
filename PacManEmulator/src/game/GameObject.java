package game;
// test
import java.awt.*;

public abstract class GameObject {
	/**
	 * The position of the game object
	 */
	protected Point position;

	/**
	 * GameObject constructor used to initialize position.
	 */
	public GameObject(double x, double y) {
		this.position = new Point(x, y);
	}

	/**
	 * Called once per frame, describes how to draw the given object to the screen
	 * 
	 * @param brush the graphics object used to draw
	 */
	abstract public void draw(Graphics brush);

	/**
	 * Called once per frame to update position, velocity, etc.
	 */
	abstract public void update();

	 /**
     * Returns the current position of this game object in pixel coordinates.
     *
     * <p>The position represents the center point of the object on the screen,
     * and is used for rendering and collision detection.</p>
     *
     * @return a Point representing the object's current (x, y) position
     */
	public Point getPosition() {
        return position;
    }
}
