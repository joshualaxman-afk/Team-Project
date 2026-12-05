package TeamProject;

import java.util.Arrays;

/**
 * Where the block is on the board. The block is a 1x1x2 rectangular box, so it is
 * always in one of three orientations:
 *   ONE   - standing upright, covering a single cell
 *   HORIZ - lying down, covering two cells side by side (same y)
 *   VERT  - lying down, covering two cells stacked (same x)
 *
 * A Position is just the list of cells (Points) the block covers. It also knows how
 * to work out where the block ends up after rolling in a Direction.
 *
 * Positions are stored in a normalized order (see the constructor), which lets equals()
 * and hashCode() treat two Positions covering the same cells as identical. That is
 * what lets Board use them as keys in its hash tables.
 * @author NathanPhillips
 */
// INVARIANT: !points[0].equals(points[1]) && points.length <= MAX_POINT_LENGTH && points.length >= 1
public class Position {
	/** The most cells the block can cover at once (lying down). */
	public static final int MAX_POINT_LENGTH = 2;

	private final Point[] points; // The 1 or 2 cells covered. Two-cell arrays are kept in sorted order.

	/** @return the cells this position covers (1 or 2 points) */
	public Point[] points() {
		return this.points;
	}

	/**
	 * Creates a position from an array of 1 or 2 points.
	 *
	 * For two points, the order is normalized so the "smaller" point is always first:
	 * the lower y when they share an x, or the lower x when they share a y. This means
	 * the same two cells always produce an identical Position regardless of the order
	 * they were given in.
	 *
	 * NOTE: the swap modifies the array that was passed in, and that same array is stored
	 * (it isn't copied), so don't reuse or modify it after creating a Position.
	 *
	 * @param points the cells covered by the block
	 */
	public Position(Point[] points) {
		if(
			points.length == 2 && (
				(points[0].x() == points[1].x() && points[0].y() > points[1].y()) ||
				(points[0].y() == points[1].y() && points[0].x() > points[1].x())
			)
		) {
			// Out of order, so swap them
			Point tempPoint = points[0];
			points[0] = points[1];
			points[1] = tempPoint;
		}

		this.points = points;
	}

	/** Creates an upright (single cell) position. */
	public Position(Point point) {
		this(new Point[] { point });
	}

	/** Creates an upright position from raw coordinates. */
	public Position(int x, int y) {
		this(new Point(x, y));
	}

	/** Creates a lying-down (two cell) position. */
	public Position(Point firstPoint, Point secondPoint) {
		this(new Point[] { firstPoint, secondPoint });
	}

	/** Creates a lying-down position from raw coordinates of both cells. */
	public Position(int x0, int y0, int x1, int y1) {
		this(new Point(x0, y0), new Point(x1, y1));
	}

	/**
	 * Works out which orientation the block is in.
	 *
	 * @return ONE if it covers a single cell, HORIZ if its two cells share a y,
	 *         otherwise VERT
	 */
	public PositionType getPositionType() {
		if (this.points().length == 1) {
			return PositionType.ONE;
		}
		Point firstPoint = this.points()[0];
		Point secondPoint = this.points()[1];
		if (firstPoint.y() == secondPoint.y()) {
			return PositionType.HORIZ;
		}

		return PositionType.VERT;
	}

	/**
	 * Applies an offset to this position and returns the new position.
	 * The offset is itself a Position, holding the amount to add to each point.
	 * Which case runs depends on how many points each side has:
	 *
	 *   1 point  + 2-point offset -> 2-point result (standing block tips over)
	 *   2 points + 1-point offset -> 1-point result (lying block stands up)
	 *   same number of points     -> each point is shifted by the matching offset point
	 *
	 * NOTE: If the offset needs only has a single point and the current position
	 * has two positions, then the point closest to zero will be used for the
	 * offset.
	 * (In other words, a lying block is anchored by its smaller corner, the point
	 * with the lowest x and y, before the offset is added.)
	 *
	 * @param offset how far to move each point
	 * @return the resulting position (this position is not modified)
	 */
	public Position fromOffset(Position offset) {
		// Standing -> lying: add each of the two offset points to the single point,
		// producing the two cells the block will now cover.
		if (this.points().length == 1 && offset.points().length == 2) {
			Point point = this.points()[0];
			Point firstOffsetPoint = offset.points()[0];
			Point secondOffsetPoint = offset.points()[1];
			return new Position(point.x() + firstOffsetPoint.x(), point.y() + firstOffsetPoint.y(),
					point.x() + secondOffsetPoint.x(), point.y() + secondOffsetPoint.y());
		}

		// Lying -> standing: anchor at the smaller corner of the two cells, then add
		// the single offset point to get the one cell the block will stand on.
		if (this.points().length == 2 && offset.points().length == 1) {
			Point firstPoint = this.points()[0];
			Point secondPoint = this.points()[1];
			Point point = new Point(Math.min(firstPoint.x(), secondPoint.x()),
					Math.min(firstPoint.y(), secondPoint.y()));

			Point offsetPoint = offset.points()[0];
			return new Position(point.x() + offsetPoint.x(), point.y() + offsetPoint.y());
		}

		// Same size on both sides (lying -> lying): shift each point by its matching offset point.
		// NOTE: this is only expected to run with two points each. With one point each,
		// newPoints would be left with a null second slot. The offset table below never
		// pairs a one-point position with a one-point offset, so that doesn't happen.
		Point[] newPoints = new Point[MAX_POINT_LENGTH];
		for (int i = 0; i < this.points().length; i++) {
			Point thisPoint = this.points()[i];
			Point offsetPoint = offset.points()[i];
			newPoints[i] = new Point(thisPoint.x() + offsetPoint.x(), thisPoint.y() + offsetPoint.y());
		}

		return new Position(newPoints);
	}

	/**
	 * Lookup table of the offset to use for every orientation and direction of roll.
	 * Row = orientation (ordinal of PositionType), column = direction (ordinal of Direction).
	 * This assumes PositionType is declared as ONE, HORIZ, VERT and Direction as
	 * UP, DOWN, LEFT, RIGHT, matching the order below. "UP" here means +y.
	 *
	 * In each row, "x, y" pairs are added to the block's current cell(s) by fromOffset().
	 */
	// INVARIANT: typeToPositionOffsets[PositionType][Direction] == pointOffset.
	private static Position[][] typeToPointOffsets = { { // ONE (standing at (x, y)) -> tips over to lie on the two cells in that direction
			new Position(0, 1, 0, 2), // UP:    lies on (x, y+1) and (x, y+2)
			new Position(0, -1, 0, -2), // DOWN:  lies on (x, y-1) and (x, y-2)
			new Position(-1, 0, -2, 0), // LEFT:  lies on (x-1, y) and (x-2, y)
			new Position(1, 0, 2, 0) // RIGHT: lies on (x+1, y) and (x+2, y)
			},

			{ // HORIZ (lying on (x, y) and (x+1, y), anchored at the smaller corner (x, y))
					new Position(0, 1, 0, 1), // UP:    rolls over, both cells shift +1 in y
					new Position(0, -1, 0, -1), // DOWN:  rolls over, both cells shift -1 in y
					new Position(-1, 0), // LEFT:  stands up at (x-1, y)
					new Position(2, 0) // RIGHT: stands up at (x+2, y)
			},

			{ // VERT (lying on (x, y) and (x, y+1), anchored at the smaller corner (x, y))
					new Position(0, 2), // UP:    stands up at (x, y+2)
					new Position(0, -1), // DOWN:  stands up at (x, y-1)
					new Position(-1, 0, -1, 0), // LEFT:  rolls over, both cells shift -1 in x
					new Position(1, 0, 1, 0) // RIGHT: rolls over, both cells shift +1 in x
			} };

	/**
	 * Returns the position the block would be in after rolling one step in the given
	 * direction. This does not check whether the new position is on the board or
	 * whether the block fell off; Board does that.
	 *
	 * @param direction which way to roll
	 * @return the new position
	 */
	public Position goToDirection(Direction direction) {
		return this.fromOffset(Position.typeToPointOffsets[this.getPositionType().ordinal()][direction.ordinal()]);
	}

	/**
	 * Two Positions are equal if they have the same number of points and the same
	 * points in the same order. The constructor sorts two-point positions, so equal
	 * sets of cells always line up.
	 * NOTE: passing null throws a NullPointerException instead of returning false.
	 */
	@Override
	public boolean equals(Object otherObject) {
		// Must be exactly a Position
		if (!(otherObject.getClass() == Position.class)) {
			return false;
		}

		Position other = (Position) (otherObject);

		// A standing block never equals a lying one
		if (other.points().length != this.points().length) {
			return false;
		}

		// Compare cell by cell
		for (int i = 0; i < this.points().length; i++) {
			if (!this.points()[i].equals(other.points()[i])) {
				return false;
			}
		}

		return true;
	}

	/** Hash based on the points, consistent with equals(), so Positions work as hash table keys. */
	@Override
	public int hashCode() {
		return Arrays.hashCode(this.points());
	}

	/** Formats as the number of cells followed by the cells, e.g. "2: (1, 2) (1, 3) " (the exact point format depends on Point's toString). */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(this.points().length);
		sb.append(": ");
		for (Point point : this.points()) {
			sb.append(point);
			sb.append(" ");
		}

		return sb.toString();
	}
}