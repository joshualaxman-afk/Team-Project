package TeamProject;

/**
 * Represents the level layout: which grid cells have floor tiles and
 * where the goal (win) cell is. The board is stored as a 2D boolean grid
 * indexed as board[y][x], where true means a floor tile exists at that cell.
 *
 * The Board can also solve itself. It builds a graph whose vertices are every
 * reachable block Position and whose edges are single moves (roll up/down/left/right).
 * A breadth-first search over that graph then gives the shortest sequence of moves
 * from any start position to the goal.
 *
 * @author joshualaxman + NathanPhillips
 */
import java.util.ArrayList;
import java.util.function.Function;

import edu.princeton.cs.algs4.BreadthFirstPaths;
import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.SeparateChainingHashST;

public class Board {
	private Point winPoint;     // The goal cell the block must stand on (upright) to win
	private boolean[][] board;  // board[y][x] is true if there is a floor tile at (x, y)
	private boolean hasWinPoint = false; // Whether the level text actually contained a goal character

	/**
	 * Creates a board directly from an existing tile grid and goal point.
	 * NOTE: this constructor does not call buildGraph(), so solveBoard() will not
	 * work on a board created this way.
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
		// Forces a winPoint to prevent null values. (-1, -1) is off the grid, so it
		// can never be reached.
		// NOTE: with no goal, buildGraph() starts from an off-board position and
		// produces an empty graph, so solveBoard() will fail on such a level.
		if(!hasWinPoint) {
			this.winPoint = new Point(-1,-1);
		}

		// Precompute the move graph so solveBoard() can run BFS later
		this.buildGraph();

	}

	/** @return the number of columns in the grid */
	public int getWidth() {
		return board[0].length;
	}

	/** @return the number of rows in the grid */
	public int getHeight() {
		return board.length;
	}

	/**
	 * @return the goal cell. For boards parsed from text with no goal character,
	 * this is the placeholder (-1, -1) rather than null.
	 */
	public Point getWinPoint() {
		return winPoint;
	}

	/**
	 * Checks whether there is a floor tile at the given point.
	 * Points outside the grid count as having no tile.
	 * The goal cell counts as having a tile, even though its grid entry is false,
	 * so the block is allowed to stand on it.
	 *
	 * @param point the cell to check
	 * @return true if the cell is in bounds and has a floor tile (or is the goal)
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

	// ------------------------------------------------------------------
	// Solver: graph of block positions
	// ------------------------------------------------------------------

	/** Undirected graph. Each vertex is one Position; each edge is one legal move between two Positions. */
	private Graph positionGraph = null;
	public Graph getPositionGraph() {
		return this.positionGraph;
	}

	/** Maps vertex number -> Position (the index in the list is the vertex id). */
	private ArrayList<Position> vertexToPosition = new ArrayList<>();
	public Position getVertexToPosition(int vertex) {
		return this.vertexToPosition.get(vertex);
	}

	/** Maps Position -> vertex number (the reverse of vertexToPosition). */
	private SeparateChainingHashST<Position, Integer> positionToVertex = new SeparateChainingHashST<>();

	/** Simple ordered pair, used as a hash key for "moving from first to second". */
	private static record Pair<Type>(Type first, Type second) {}

	/**
	 * Remembers which Direction moves the block from one Position to another.
	 * Both (a -> b) and (b -> a) are stored, since the reverse move is just the
	 * flipped direction. The graph itself only knows that two positions are
	 * connected, so this is what lets solveBoard() turn a path back into moves.
	 */
	private SeparateChainingHashST<Pair<Position>, Direction> positionPairToDirection = new SeparateChainingHashST<>();

	/**
	 * Builds the graph of all positions reachable from the goal.
	 *
	 * The search starts at the goal (upright on winPoint) and explores outward.
	 * This works because every move is reversible, so a position that can be
	 * reached from the goal is also one that can reach the goal. Searching from the
	 * goal builds one graph that can solve the level from any starting position.
	 * Positions where the block would fall off are never added.
	 */
	private void buildGraph() {

		/// Build out the dynamic adjacency list.
		// NOTE: The algs4 {@code Graph} has a fixed adjacent array, which is fundamentally incompatible with buildGraph(). As such, an
		// adjacency list is built first and then converted into a Graph to BreadthFirstPaths can read it.
		ArrayList<ArrayList<Integer>> vertexToAdjacentVertices = new ArrayList<>();

		// Helper: registers a Position as a new vertex. The new vertex id is the next free
		// index, and it is recorded in both lookup tables with an empty neighbor list.
		Function<Position, Integer> addNewVertexWithPosition = (position) -> {
			Integer result = vertexToAdjacentVertices.size();
			vertexToAdjacentVertices.add(new ArrayList<Integer>());
			this.vertexToPosition.add(position);
			this.positionToVertex.put(position, result);
			return result;
		};

		// Work list of positions still to expand. It is used as a stack (items are removed
		// from the end), so this is a depth-first traversal. Order doesn't matter here;
		// the BFS in solveBoard() is what finds shortest paths.
		ArrayList<Position> positionsToBuild = new ArrayList<>();
		positionsToBuild.add(new Position(this.winPoint));
		while(!positionsToBuild.isEmpty()) {
			Position position = positionsToBuild.remove(positionsToBuild.size() - 1);

			// Skip positions that are off the board, and skip the goal if it shows up
			// again while other positions are still waiting.
			// NOTE: the goal is only expanded when it is first popped (stack size 0 after
			// removal). It is already registered after that, so this is just a safeguard.
			if(this.isFailurePosition(position) || (
				positionsToBuild.size() > 1 && this.isWinPosition(position)
			)) {
				continue;
			}

			// If this position was already registered AND already has neighbors,
			// it has been expanded before, so there is nothing more to do.
			Integer vertex = this.positionToVertex.get(position);
			if(vertex != null && vertexToAdjacentVertices.get(vertex).size() > 0) {
				continue;
			}

			// Otherwise make sure the position has a vertex id.
			if(vertex == null) {
				vertex = addNewVertexWithPosition.apply(position);
			}

			// Try rolling the block in every direction from this position.
			for(Direction direction : Direction.values()) {
				Position newPosition = position.goToDirection(direction);

				// Ignore moves that do nothing, or that make the block fall off the board.
				if(
					newPosition.equals(position) ||
					this.isFailurePosition(newPosition)
				) {
					continue;
				}

				// Record the direction used for this move, and the opposite direction for
				// the reverse move, so paths can be converted back into moves later.
				this.positionPairToDirection.put(new Pair<>(position, newPosition), direction);
				this.positionPairToDirection.put(new Pair<>(newPosition, position), direction.flip());

				// Find (or create) the vertex for the position we landed on.
				boolean wasntAddedBefore = false;
				Integer newVertex = this.positionToVertex.get(newPosition);
				if(newVertex == null) {
					wasntAddedBefore = true;
					newVertex = addNewVertexWithPosition.apply(newPosition);
				}

				// Connect the current vertex to the new one.
				vertexToAdjacentVertices.get(vertex).add(newVertex);

				// Only queue brand-new positions for expansion.
				if(wasntAddedBefore) {
					positionsToBuild.add(newPosition);
				}
			}
		}

		/// Use that dynamic adjacency list and put it into a graph.
		// Now that the vertex count is known, create the fixed-size algs4 Graph and copy every
		// edge in. Graph.addEdge is undirected, so each connection ends up recorded
		// twice (once from each side). That is harmless for BFS.
		this.positionGraph = new Graph(vertexToAdjacentVertices.size());
		for(int i = 0; i < vertexToAdjacentVertices.size(); i++) {
			ArrayList<Integer> adjacentVertices = vertexToAdjacentVertices.get(i);
			for(Integer adjacentVertex : adjacentVertices) {
				this.positionGraph.addEdge(i, adjacentVertex);
			}
		}
	}

	/**
	 * Finds the shortest sequence of moves that takes the block from
	 * startPosition to the goal.
	 *
	 * NOTE: throws a NullPointerException if startPosition is not in the graph
	 * (off the board or unreachable), and also if the goal can't be reached from it
	 * (BFS returns null). Callers should be prepared for that.
	 *
	 * @param startPosition where the block currently is
	 * @return the directions to roll, in order, to reach the goal
	 */
	public ArrayList<Direction> solveBoard(Position startPosition) {
		ArrayList<Direction> result = new ArrayList<>();

		// Look up the graph vertices for the start and the goal
		int startVertex = this.positionToVertex.get(startPosition);
		int endVertex = this.positionToVertex.get(new Position(this.winPoint));

		// Breadth-first search guarantees the path with the fewest moves
		BreadthFirstPaths bfs = new BreadthFirstPaths(this.positionGraph, startVertex);

		// Walk the path vertex by vertex. For each consecutive pair of positions,
		// look up which Direction links them and add it to the result.
		Position pastPosition = startPosition;
		for (Integer vertex : bfs.pathTo(endVertex)) {
			Position currentPosition = this.vertexToPosition.get(vertex);

			// The path begins with the start vertex itself, which needs no move.
			if(currentPosition.equals(pastPosition)) {
				continue;
			}

			result.add(this.positionPairToDirection.get(new Pair<>(pastPosition, currentPosition)));
			pastPosition = currentPosition;
		}

		return result;
	}
}
