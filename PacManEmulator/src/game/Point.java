package game;

/*
CLASS: Point
DESCRIPTION: Ah, if only real-life classes were this straight-forward. We'll
             use 'Point' throughout the program to store and access 
             coordinates.
*/

public class Point implements Cloneable {
	// Points representing unit vectors in the 4 cardinal directions
	public static final Point UP = new Point(0, -1);
	public static final Point DOWN = new Point(0, 1);
	public static final Point LEFT = new Point(-1, 0);
	public static final Point RIGHT = new Point(1, 0);

	public final double x, y;

	public Point(double inX, double inY) {
		x = inX;
		y = inY;
	}

	//added sjp
	//	public double getX() { return x; }

	//	public double getY() { return y; }

	//	public void setX(double x) { this.x = x; }

	//	public void setY(double y) { this.y = y; }

	/**
	 * Calculates a new point representing the difference between the two points
	 *
	 * @param p the point to be subtracted from thie point
	 * @return a new point with the {@code x} value equal to <code>this.x - p.x</code> and the y value equal to
	 * <code>this.y - p.y</code>
	 */
	public Point minus(Point p) {
		return new Point(this.x - p.x, this.y - p.y);
	}

	public Point clone() {
		return new Point(x, y);
	}

	@Override
	public String toString() {
		return "(%.2f, %.2f)".formatted(x, y);
	}
}