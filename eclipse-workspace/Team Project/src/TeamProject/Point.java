package TeamProject;

import java.util.Objects;

/**
 * An immutable (x, y) coordinate on the board grid. As a record, it
 * automatically gets a constructor, the x() and y() accessors, and toString().
 *
 * @param x the column (0 is the leftmost column)
 * @param y the row index into the board grid
 * @author NathanPhillips
 */
public record Point(int x, int y) {

	/**
	 * Two points are equal if they have the same x and y. (Records already generate
	 * this behavior automatically, so this override is optional; it's written out
	 * explicitly here.)
	 *
	 * @param otherObject the object to compare against
	 * @return true if otherObject is a Point with the same coordinates
	 */
	@Override
	public boolean equals(Object otherObject) {
		// Same object in memory: trivially equal
		if (this == otherObject) {
			return true;
		}

		// Reject anything that isn't exactly a Point
		if (otherObject.getClass() != Point.class) {
			return false;
		}

		// Safe to cast now; equal only if both coordinates match
		Point other = (Point) (otherObject);
		return other.x() == this.x() && other.y() == this.y();
	}

	/**
	 * Hash code built from x and y. Must stay consistent with equals(): points that
	 * are equal must produce the same hash, which is what lets Points work
	 * correctly in HashSets and HashMaps (useful for a solver tracking visited
	 * states).
	 */
	@Override
	public int hashCode() {
		return Objects.hash(this.x, this.y);
	}

	public static Point positionToMinPoint(Position position) {
		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		for (Point point : position.points()) {
			minX = Math.min(minX, point.x());
			minY = Math.min(minY, point.y());
		}

		return new Point(minX, minY);
	}

	@Override
	public String toString() {
		return String.format("%d, %d", this.x(), this.y());
	}
}