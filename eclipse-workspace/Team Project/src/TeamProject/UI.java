package TeamProject;

import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;

import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.SeparateChainingHashST;

/**
 * Handles all drawing for the game using StdDraw. Everything is static, so
 * there is no UI object to create. Call init() once, then call the draw methods
 * whenever the screen needs to be updated.
 *
 * Every method checks the "enabled" flag first, so the UI can be switched off
 * (e.g. for automated testing or running without a window).
 * @author joshualaxman + NathanPhillips
 */
public class UI {
	private static final int CELL_PIXEL_SIZE = 50; // Each grid cell is drawn as a 50x50 pixel square
	private static boolean enabled = true;         // When false, every draw method does nothing
	private static boolean isGraphEnabled = true;
	// Board dimensions in cells, saved by init() so the win/lose screens
	// can center their text without needing the Board passed in.
	private static int boardWidth = 1;
	private static int boardHeight = 1;

	/** Turns all drawing on or off. */
	
	public static void setEnabled(boolean e) {
		enabled = e;
	}

	public static void setIsGraphEnabled(boolean newIsGraphEnabled) {
		isGraphEnabled = newIsGraphEnabled;
	}

	public static void toggleIsGraphEnabled() {
		setIsGraphEnabled(!isGraphEnabled);
	}


	/**
	 * Sets up the drawing window for the given board.
	 * Call once before the game starts.
	 *
	 * @param board the board whose size determines the window size
	 */
	public static void init(Board board) {
		if(!enabled) return;
		int width = board.getWidth();
		int height = board.getHeight();

		// Save the size for the win/lose screens
		boardWidth = width;
		boardHeight = height;

		// Window size in pixels = grid size * pixels per cell
		StdDraw.setCanvasSize(width * CELL_PIXEL_SIZE, height * CELL_PIXEL_SIZE);

		// Cell centers land on integer coordinates
		// (the -0.5 / +0.5 offsets make cell (0,0) span from -0.5 to 0.5)
		StdDraw.setXscale(-0.5, width - 0.5);
		StdDraw.setYscale(-0.5, height - 0.5);
		StdDraw.enableDoubleBuffering(); // Avoids flicker
	}

	/**
	 * Draws one full frame of the game: floor tiles, the goal, and the block.
	 *
	 * @param block the player's block (may be null to draw only the board)
	 * @param board the level to draw
	 */
	public static void drawBoard(Board board) {
		if (!enabled) return;
		StdDraw.clear(Color.DARK_GRAY);
		drawFloorAndGoal(board); 
	}
	
	public static void drawBlock(Block block, Board board) {
		if (!enabled || block == null || block.dontDrawBlock()) {
			return;
		}
		
		Block.BlockDrawInfo drawInfo = block.getCurrentBlockDrawInfo(board);		
		DoublePoint startPoint = drawInfo.startPoint();
		DoublePoint halfSize = drawInfo.halfSize();
		
		StdDraw.setPenColor(Color.ORANGE);
		StdDraw.filledRectangle(startPoint.x, startPoint.y, halfSize.x, halfSize.y);
	}
	
	/** Draws floor tiles and the goal. Does not clear or show(). */
	private static void drawFloorAndGoal(Board board) {
		StdDraw.setPenColor(Color.LIGHT_GRAY);
		for (int y = 0; y < board.getHeight(); y++) {
			for (int x = 0; x < board.getWidth(); x++) {
				if (board.hasBlockAt(x, y)) {
					StdDraw.filledSquare(x, board.getHeight() - 1 - y, 0.48);
				}
			}
		}

		Point win = board.getWinPoint();
		if (win != null) {
			StdDraw.setPenColor(Color.RED);
			StdDraw.filledSquare(win.x(), board.getHeight() - 1 - win.y(), 0.48);
		}
	}
	
	/**
	 * Plays the fall animation
	 * @param block
	 * @param board
	 */
	public static void playFallAnimation(Block block, Board board) {
		if(!enabled || block == null) return;
		final int FRAMES = 30;
		for(int i = 1; i <= FRAMES; i++) {
			double temp =  i/ (double) FRAMES;
			double fall = temp * temp;
			double size = 0.6 *(1-0.8 * fall); // Shrinks size of block as it falls
		}
	}

	/** Shows a green screen with the text "You Won!". */
	public static void drawWinScreen() {
		drawEndScreen(new Color(34, 139, 34), Color.WHITE, "You Won!");
	}

	/** Shows a red screen with the text "You Lost!". */
	public static void drawLoseScreen() {
		drawEndScreen(new Color(178, 34, 34), Color.WHITE, "You Lost!");
	}

	/**
	 * Shared helper for the win and lose screens: fills the whole window with a
	 * background color and writes a message in the center.
	 *
	 * @param background color that fills the window
	 * @param textColor color of the message
	 * @param message the text to display
	 */
	private static void drawEndScreen(Color background, Color textColor, String message) {
		if(!enabled) {
			return;
		}

		// clear() fills the entire canvas with one color
		StdDraw.clear(background);

		// Scale the font to the window so the text fits on small boards too:
		// about a sixth of the window width, kept between 14 and 48 points.
		int canvasWidth = boardWidth * CELL_PIXEL_SIZE;
		int fontSize = Math.max(14, Math.min(48, canvasWidth / 6));
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, fontSize));

		// Center of the grid (cell centers are at integer coordinates, so the
		// middle of an N-cell axis is (N - 1) / 2)
		double centerX = (boardWidth - 1) / 2.0;
		double centerY = (boardHeight - 1) / 2.0;

		StdDraw.setPenColor(textColor);
		StdDraw.text(centerX, centerY, message);

		StdDraw.show();
	}

	/**
	 * Draws the position graph (from Board) on top of the board: a dot for every
	 * block position and a line for every possible move between them.
	 *
	 * NOTE: This is separate from drawing the board (Or rest of the screen) in order to make this a toggleable option by the user.
	 *
	 * @param board the board whose graph should be drawn
	 */
	// NOTE: Will not refresh screen, that needs to be done by the caller.
	private static void drawGraph(Board board) {
		if(!(enabled && isGraphEnabled)) {
			return;
		}

		// Groups graph vertices by the grid cell they are drawn in
		SeparateChainingHashST<Point, ArrayList<Integer>> pointToOccupantVertices = new SeparateChainingHashST<>();

		/// The movement logic of the game makes it so that, even in one place, multiple positions can exist, as such, they
		/// need space to fit in the board for the graph.
		// Step 1: for each vertex, find its cell (the min point of its position) and add
		// the vertex to that cell's list.
		Graph positionGraph = board.getPositionGraph();
	 	for(int i = 0; i < positionGraph.V(); i++) {
	 		Point currentPoint = Point.positionToMinPoint(board.getVertexToPosition(i));
	 		ArrayList<Integer> currentVertices = pointToOccupantVertices.get(currentPoint);
			if(currentVertices == null) {
				currentVertices = new ArrayList<>();
				pointToOccupantVertices.put(currentPoint, currentVertices);
			}

			currentVertices.add(i);
		}

    	/// Figure out where the points are, so that lines can be drawn to them.
    	// Step 2: when several vertices share a cell, spread them out in a small grid
    	// inside that cell so the dots don't land on top of each other.
    	DoublePoint[] vertexToDoublePoint = new DoublePoint[positionGraph.V()];
    	for(int i = 0; i < positionGraph.V(); i++) {
    		Point currentPoint = Point.positionToMinPoint(board.getVertexToPosition(i));
    		ArrayList<Integer> occupantVertices = pointToOccupantVertices.get(currentPoint);
    		int maxOccupancy = occupantVertices.size();
    		int width = (int)(Math.sqrt(maxOccupancy)); // Dots per row in the mini grid
    		double startX = (double)(currentPoint.x());
    		double startY = board.getHeight() - 1 - ((double)(currentPoint.y()) + 0.1);
    		double sizeX = 1 / (double)(width);
    		double sizeY = (1 / (double)(width + 1)) - 0.2; // Add one for possible remainder.
    		for(int j = 0; j < maxOccupancy; j++) {
	    		double x = ((j % width) * sizeX) + startX;
	    		double y = ((int)(j / width) * sizeY) + startY;

	    		vertexToDoublePoint[occupantVertices.get(j)] = new DoublePoint(x, y);
    		}
    	}

    	/// Draw dots and their corresponding lines.
    	// Step 3: draw a line along every edge, then the dots on top so they sit above the lines.
    	StdDraw.setPenColor(Color.BLUE);
    	StdDraw.setPenRadius(0.005);
		for(int i = 0; i < positionGraph.V(); i++) {
			DoublePoint currentPoint = vertexToDoublePoint[i];
			for(Integer adjacentVertex : positionGraph.adj(i)) {
    			DoublePoint adjacentPoint = vertexToDoublePoint[adjacentVertex];
    			StdDraw.line(currentPoint.x, currentPoint.y, adjacentPoint.x, adjacentPoint.y);
			}
		}

    	for(DoublePoint point : vertexToDoublePoint) {
    		StdDraw.filledCircle(point.x, point.y, 0.1);
    	}

    }
	
	/**
	 * Every draw function acts as a layer, as such, one can not be said to be the "final" layer drawn before showing
	 * it to the user. As such, this responsibility is given to whoever calls the draw functions. This is with the 
	 * exception of the win/lose screens, as those are the only layers when they are called.
	 */
	public static void show() {
		StdDraw.show();
	}
	
	/**
	 * Uses the default way of drawing layers so that the user doesn't have to write it.
	 */
	public static void drawGame(Block block, Board board) {
		if(!enabled) {
			return;
		}

		drawBoard(board);
		drawBlock(block, board);
		drawGraph(board);
		show();
	}
}
