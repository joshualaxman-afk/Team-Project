package TeamProject;

/**
 * Represents the level layout: which grid cells have floor tiles and
 * where the goal (win) cell is. The board is stored as a 2D boolean grid
 * indexed as board[y][x], where true means a floor tile exists at that cell.
 * @author joshualaxman + NathanPhillips
 */
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.function.Function;

import edu.princeton.cs.algs4.Bag;
import edu.princeton.cs.algs4.BreadthFirstPaths;
import edu.princeton.cs.algs4.Edge;
import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.princeton.cs.algs4.StdOut;

public class Board {
	
	// The point that the player starts at and
	// the goal cell the block must stand on (upright) to win respectively.
	private Point startingPoint, winPoint;
	private boolean[][] board;  // board[y][x] is true if there is a floor tile at (x, y)

	/**
	 * Creates a board directly from an existing tile grid and goal point.
	 *
	 * @Param
	 * @param winPoint the goal cell
	 * @param hasBlockAt grid of floor tiles, indexed [y][x]
	 */
	public Board(Point startingPoint, Point winPoint, boolean[][] hasBlockAt) {
		this.board = hasBlockAt;

		this.startingPoint = startingPoint;
		this.setBlockAt(this.startingPoint, true);
		this.winPoint = winPoint;
		this.setBlockAt(this.winPoint, true);
	}

	/**
	 * Creates a board by parsing an array of text lines, one string per row.
	 * Each character is either a floor tile, the goal, or empty space.
	 *
	 * INVARIANT: blockChar != winChar.
	 *
	 * @param boardLines the level layout, top row first
	 * @param blockChar the character that represents a floor tile (e.g. '#'); it has a block underneath.
	 * @param startingChar, the place where the player starts out at; it has a block underneath.
	 * @param winChar, the character that represents the goal (e.g. 'G')
	 */
	public Board(String[] boardLines, char blockChar, char startingChar, char winChar) throws InputMismatchException {
		// Height is the number of lines; width is the length of the longest line,
		// so rows of different lengths are still safely stored in a rectangular grid
		int sizeX = Integer.MIN_VALUE;
		int sizeY = boardLines.length;
		for (String line : boardLines) {
			sizeX = Math.max(sizeX, line.length());
		}

		this.board = new boolean[sizeY][sizeX];
		boolean hasStartingPoint = false, hasWinPoint = false;
		for (int y = 0; y < boardLines.length; y++) {
			String line = boardLines[y];
			for (int x = 0; x < line.length(); x++) {
				char currentChar = line.charAt(x);
				// Mark a floor tile only where the character matches blockChar.
				// Anything else (spaces, the goal char) stays false.
				this.board[y][x] = (
					currentChar == blockChar || currentChar == startingChar || currentChar == winChar
				);
				
				// Remember where the goal is
				if (currentChar == winChar) {
					hasWinPoint = true;
					this.winPoint = new Point(x, y);
				}
				
				if(currentChar == startingChar) {
					hasStartingPoint = true;
					this.startingPoint = new Point(x, y);
				}
			}
		}
		
		if(!hasStartingPoint || !hasWinPoint) {
			throw new InputMismatchException("You are missing either a starting point or a win point in your board lines!");
		}
		
		this.buildGraph();
	}
	
	public Board(char blockChar, char startingChar, char winChar, String ...boardLines) {
		this(boardLines, blockChar, startingChar, winChar);
	}

	/** @return the number of columns in the grid */
	public int getWidth() {
		return board[0].length;
	}

	/** @return the number of rows in the grid */
	public int getHeight() {
		return board.length;
	}
	
	/** @return The starting point of the board */
	public Point getStartingPoint() {
		return this.startingPoint;
	}

	/** @return the goal cell, or null if the level has none */
	public Point getWinPoint() {
		return winPoint;
	}
	
	private boolean isOutOfBounds(Point point) {
		return point.y() < 0 || point.y() >= board.length || point.x() < 0 || point.x() >= board[0].length;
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
		if (isOutOfBounds(point)) {
			return false;
		}
		return this.board[point.y()][point.x()];
	}

	/** Convenience overload that takes raw coordinates instead of a Point. */
	public boolean hasBlockAt(int x, int y) {
		return this.hasBlockAt(new Point(x, y));
	}
	
	private void setBlockAt(Point point, boolean value) {
		if(this.isOutOfBounds(point)) {
			return;
		}
		
		this.board[point.y()][point.x()] = value;
	}

	/**
	 * Determines whether the block has lost, meaning at least one cell
	 * it occupies has no floor tile under it (it fell off the board).
	 *
	 * @param position the block's position (1 or 2 cells)
	 * @return true if the position is a losing one
	 */
	public boolean isFailurePosition(Position position) {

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
	
	private Graph positionGraph = null;
	public Graph getPositionGraph() {
		return this.positionGraph;
	}
	
	private ArrayList<Position> vertexToPosition = new ArrayList<>();
	public Position getVertexToPosition(int vertex) {
		return this.vertexToPosition.get(vertex);
	}
	
	private SeparateChainingHashST<Position, Integer> positionToVertex = new SeparateChainingHashST<>();
	
	private static record Pair<Type>(Type first, Type second) {}
	private SeparateChainingHashST<Pair<Position>, Direction> positionPairToDirection = new SeparateChainingHashST<>();
	private void buildGraph() {
		
		/// Build out the dynamic adjacency list.
		// NOTE: The algs4 {@code Graph} has a fixed adjacent array, which is fundamentally incompatible with buildGraph(). As such, an
		// adjacency list is built first and then converted into a Graph to BreadthFirstPaths can read it.
		ArrayList<ArrayList<Integer>> vertexToAdjacentVertices = new ArrayList<>();	
		Function<Position, Integer> addNewVertexWithPosition = (position) -> {
			Integer result = vertexToAdjacentVertices.size();
			vertexToAdjacentVertices.add(new ArrayList<Integer>());
			this.vertexToPosition.add(position);
			this.positionToVertex.put(position, result);
			return result;
		};
		
		ArrayList<Position> positionsToBuild = new ArrayList<>();
		positionsToBuild.add(new Position(this.winPoint));
		while(!positionsToBuild.isEmpty()) {
			Position position = positionsToBuild.remove(positionsToBuild.size() - 1);
			if(this.isFailurePosition(position) || (
				positionsToBuild.size() > 1 && this.isWinPosition(position)
			)) {
				continue;
			}
			
			Integer vertex = this.positionToVertex.get(position);
			if(vertex != null && vertexToAdjacentVertices.get(vertex).size() > 0) {
				continue;
			}
			
			if(vertex == null) {
				vertex = addNewVertexWithPosition.apply(position);
			}
			
			for(Direction direction : Direction.values()) {
				Position newPosition = position.goToDirection(direction);
				if(
					newPosition.equals(position) ||	
					this.isFailurePosition(newPosition)
				) {
					continue;
				}
				
				this.positionPairToDirection.put(new Pair<>(position, newPosition), direction);
				this.positionPairToDirection.put(new Pair<>(newPosition, position), direction.flip());
				
				boolean wasntAddedBefore = false;
				Integer newVertex = this.positionToVertex.get(newPosition);
				if(newVertex == null) {
					wasntAddedBefore = true;
					newVertex = addNewVertexWithPosition.apply(newPosition);
				}
				
				vertexToAdjacentVertices.get(vertex).add(newVertex);
				if(wasntAddedBefore) {
					positionsToBuild.add(newPosition);
				}
			}
		}
		
		/// Use that dynamic adjacency list and put it into a graph.
		this.positionGraph = new Graph(vertexToAdjacentVertices.size());
		for(int i = 0; i < vertexToAdjacentVertices.size(); i++) {
			ArrayList<Integer> adjacentVertices = vertexToAdjacentVertices.get(i);
			for(Integer adjacentVertex : adjacentVertices) {
				this.positionGraph.addEdge(i, adjacentVertex);
			}
		}
	}
	
	private String directionsToCompactDirections(ArrayList<Direction> directions) {
		char[] temp = new char[directions.size()];
		for(int i = 0; i < directions.size(); i++) {
			temp[i] = Direction.directionToLetterShorthand(directions.get(i));
		}
		
		return new String(temp);
	}
	
	public ArrayList<Direction> solveBoard(Position startPosition) {
		ArrayList<Direction> result = new ArrayList<>();
		int startVertex = this.positionToVertex.get(startPosition);
		int endVertex = this.positionToVertex.get(new Position(this.winPoint));
		BreadthFirstPaths bfs = new BreadthFirstPaths(this.positionGraph, startVertex);

		Position pastPosition = startPosition;
		for (Integer vertex : bfs.pathTo(endVertex)) {
			Position currentPosition = this.vertexToPosition.get(vertex);
			if(currentPosition.equals(pastPosition)) {
				continue;
			}
			
			result.add(this.positionPairToDirection.get(new Pair<>(pastPosition, currentPosition)));
			pastPosition = currentPosition;
		}
		
		StdOut.printf(
			"Compact Solution from %s: %s\n", startPosition.toString(), directionsToCompactDirections(result)
		);
		
		return result;
	}
	
	public ArrayList<Direction> solveBoard() {
		return solveBoard(new Position(this.startingPoint));
	}
}
