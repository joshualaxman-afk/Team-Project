package TeamProject;

/**
 * Represents the level layout: which grid cells have floor tiles and
 * where the goal (win) cell is. The board is stored as a 2D boolean grid
 * indexed as board[y][x], where true means a floor tile exists at that cell.
 * @author joshualaxman + NathanPhillips
 */
public class Board {
	private Point winPoint;     // The goal cell the block must stand on (upright) to win
	private boolean[][] board;  // board[y][x] is true if there is a floor tile at (x, y)
	private boolean hasWinPoint = false;

	/**
	 * Creates a board directly from an existing tile grid and goal point.
	 *
	 * @param winPoint the goal cell
	 * @param hasBlockAt grid of floor tiles, indexed [y][x]
	 */
	public Board(Point winPoint, boolean[][] hasBlockAt) {
		this.winPoint = winPoint;
		this.board = hasBlockAt;
	}

	/**
	 * Creates a board by parsing an array of text lines, one string per row.
	 * Each character is either a floor tile, the goal, or empty space.
	 *
	 * INVARIANT: blockChar != winChar.
	 *
	 * @param boardLines the level layout, top row first
	 * @param blockChar the character that represents a floor tile (e.g. '#')
	 * @param winChar the character that represents the goal (e.g. 'G')
	 */
	public Board(String[] boardLines, char blockChar, char winChar) {
		// Height is the number of lines; width is the length of the longest line,
		// so rows of different lengths are still safely stored in a rectangular grid
		int sizeX = Integer.MIN_VALUE;
		int sizeY = boardLines.length;
		for (String line : boardLines) {
			sizeX = Math.max(sizeX, line.length());
		}

		this.board = new boolean[sizeY][sizeX];
		for (int y = 0; y < boardLines.length; y++) {
			String line = boardLines[y];
			for (int x = 0; x < line.length(); x++) {
				char currentChar = line.charAt(x);
				// Mark a floor tile only where the character matches blockChar.
				// Anything else (spaces, the goal char) stays false.
				this.board[y][x] = currentChar == blockChar;
				// Remember where the goal is
				if (currentChar == winChar) {
					hasWinPoint = true;
					this.winPoint = new Point(x, y);
				}
			}
		}
		//Forces a winPoint to prevent null values
		if(!hasWinPoint) {
			this.winPoint = new Point(-1,-1);
		}
	}

	/** @return the number of columns in the grid */
	public int getWidth() {
		return board[0].length;
	}

	/** @return the number of rows in the grid */
	public int getHeight() {
		return board.length;
	}

	/** @return the goal cell, or null if the level has none */
	public Point getWinPoint() {
		return winPoint;
	}

	/**
	 * Checks whether there is a floor tile at the given point.
	 * Points outside the grid count as having no tile.
	 *
	 * @param point the cell to check
	 * @return true if the cell is in bounds and has a floor tile
	 */
	public boolean hasBlockAt(Point point) {
		// Bounds check first to avoid an ArrayIndexOutOfBoundsException
		if (point.y() < 0 || point.y() >= board.length || point.x() < 0 || point.x() >= board[0].length) {
			return false;
		}
		return this.board[point.y()][point.x()] || point.equals(this.winPoint);
	}

	/** Convenience overload that takes raw coordinates instead of a Point. */
	public boolean hasBlockAt(int x, int y) {
		return this.hasBlockAt(new Point(x, y));
	}

	/**
	 * Determines whether the block has lost, meaning at least one cell
	 * it occupies has no floor tile under it (it fell off the board).
	 *
	 * @param position the block's position (1 or 2 cells)
	 * @return true if the position is a losing one
	 */
	public boolean isFailurePosition(Position position) {
		// The goal cell has no floor tile in the grid, so check for a win first;
		// otherwise standing on the goal would wrongly count as falling off
		if(this.isWinPosition(position)) {
			return false;
		}

		// Fail if any occupied cell is not supported by a floor tile
		for (int i = 0; i < position.points().length; i++) {
			Point point = position.points()[i];
			if (!this.hasBlockAt(point)) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Determines whether the block has won: it must occupy exactly one cell
	 * (standing upright) and that cell must be the goal.
	 *
	 * @param position the block's position (1 or 2 cells)
	 * @return true if the position is a winning one
	 */
	public boolean isWinPosition(Position position) {
		// A block lying down covers two cells, which can never win
		if (position.points().length != 1) {
			return false;
		}

		Point point = position.points()[0];
		return point.equals(winPoint);
	}
}