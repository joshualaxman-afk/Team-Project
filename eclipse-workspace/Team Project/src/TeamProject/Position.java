package TeamProject;

/**
 * The location of the player's block on the board. A block either stands
 * upright (occupying 1 cell) or lies on its side (occupying 2 adjacent cells),
 * so a Position holds an array of 1 or 2 Points.
 *
 * INVARIANT: !points[0].equals(points[1]) && points.length <= MAX_POINT_LENGTH && points.length >= 1
 *
 * @param points the cell(s) the block occupies
 * @author NathanPhillips
 */
public record Position(Point[] points) {
  // A block can never cover more than 2 cells
  public static final int MAX_POINT_LENGTH = 2;

  /** Upright block at a single point. */
  public Position(Point point) {
    this(new Point[] { point });
  }

  /** Upright block at the cell (x, y). */
  public Position(int x, int y) {
    this(new Point(x, y));
  }

  /** Lying block covering two points. */
  public Position(Point firstPoint, Point secondPoint) {
    this(new Point[] { firstPoint, secondPoint });
  }

  /** Lying block covering (x0, y0) and (x1, y1). */
  public Position(int x0, int y0, int x1, int y1) {
    this(new Point(x0, y0), new Point(x1, y1));
  }

  /**
   * Classifies the block's orientation.
   *
   * @return ONE if upright, HORIZ if lying left-right, VERT if lying up-down
   */
  public PositionType getPositionType() {
    if(this.points().length == 1) { return PositionType.ONE; }
    Point firstPoint = this.points()[0];
    Point secondPoint = this.points()[1];
    // Same row means the two cells sit side by side
    if(firstPoint.y() == secondPoint.y()) {
      return PositionType.HORIZ;
    }

    // Otherwise they share a column and are stacked
    return PositionType.VERT;
  }

  /**
   * Applies an offset to this position to produce the new position.
   * The shape of the offset decides how the block changes orientation.
   *
   * NOTE: If the offset has only a single point and the current position has
   * two points, the corner closest to zero (smallest x and smallest y) is used
   * as the base for the offset.
   *
   * @param offset the offset to apply (1 or 2 points)
   * @return the resulting position
   */
  public Position fromOffset(Position offset) {
    // Case 1: upright to lying. The offset has two points, so the single
    // point fans out into the two cells the block will now cover.
    if(this.points().length == 1 && offset.points().length == 2) {
      Point point = this.points()[0];
      Point firstOffsetPoint = offset.points()[0];
      Point secondOffsetPoint = offset.points()[1];
      return new Position(
        point.x() + firstOffsetPoint.x(), point.y() + firstOffsetPoint.y(),
        point.x() + secondOffsetPoint.x(), point.y() + secondOffsetPoint.y()
      );
    }

    // Case 2: lying to upright. Collapse the two cells to their
    // bottom-left corner, then add the single-point offset to land on one cell.
    if(this.points().length == 2 && offset.points().length == 1) {
      Point firstPoint = this.points()[0];
      Point secondPoint = this.points()[1];
      Point point = new Point(
        Math.min(firstPoint.x(), secondPoint.x()),
        Math.min(firstPoint.y(), secondPoint.y())
      );

      Point offsetPoint = offset.points()[0];
      return new Position(point.x() + offsetPoint.x(), point.y() + offsetPoint.y());
    }

    // Case 3: same size on both sides (lying to lying). Shift each point
    // by its matching offset point.
    Point[] newPoints = new Point[MAX_POINT_LENGTH];
    for(int i = 0; i < this.points().length; i++) {
      Point thisPoint = this.points()[i];
      Point offsetPoint = offset.points()[i];
      newPoints[i] = new Point(thisPoint.x() + offsetPoint.x(), thisPoint.y() + offsetPoint.y());
    }

    return new Position(newPoints);
  }

  // Lookup table of offsets, indexed [orientation][direction].
  // Rows follow the PositionType order (ONE, HORIZ, VERT) and columns follow
  // the Direction order (UP, DOWN, LEFT, RIGHT), since ordinal() is used to index.
  // Positive y is "up", matching StdDraw's coordinates.
  // INVARIANT: typeToPositionOffsets[PositionType][Direction] == pointOffset.
  private static Position[][] typeToPointOffsets = {
    { // ONE (upright): rolling over makes it lie across the next two cells
      new Position(0, 1, 0, 2), // UP
      new Position(0, -1, 0, -2), // DOWN
      new Position(-1, 0, -2, 0), // LEFT
      new Position(1, 0, 2, 0) // RIGHT
    },

    { // HORIZ (lying left-right)
      new Position(0, 1, 0, 1), // UP: slides up, stays lying
      new Position(0, -1, 0, -1), // DOWN: slides down, stays lying
      new Position(-1, 0), // LEFT: rolls onto its end, standing one cell left of its left end
      new Position(2, 0) // RIGHT: rolls onto its end, standing one cell past its right end
    },

    { // VERT (lying up-down)
      new Position(0, 2), // UP: stands up, two cells above its bottom end
      new Position(0, -1), // DOWN: stands up, one cell below its bottom end
      new Position(-1, 0, -1, 0), // LEFT: slides left, stays lying
      new Position(1, 0, 1, 0) // RIGHT: slides right, stays lying
    }
  };

  /**
   * Computes where the block ends up after one move in the given direction.
   *
   * @param direction the direction to roll
   * @return the new position (this Position is not modified)
   */
  public Position goToDirection(Direction direction) {
    // Look up the right offset for the current orientation and direction, then apply it
    return this.fromOffset(Position.typeToPointOffsets[this.getPositionType().ordinal()][direction.ordinal()]);
  }
}