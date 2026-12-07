package TeamProject;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.lang.reflect.Field;
import java.util.ArrayList;

import javax.swing.JFrame;

import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.SeparateChainingHashST;

/**
 * Window management and board drawing using StdDraw. Everything is static. Call
 * init() once, then use the draw methods. Menus and end screens live in their
 * own Screen classes and use the helpers here.
 *
 * Every draw method checks the "enabled" flag first, so the UI can be switched
 * off.
 * 
 * @author joshualaxman + NathanPhillips
 */
public class UI {
	private static final int CELL_PIXEL_SIZE = 50; // Each grid cell is always drawn as a 50x50 pixel square
	private static final int WINDOW_MARGIN_CELLS = 1; // Empty cells around the board in windowed mode (room for the
														// menu button)
	private static boolean enabled = true;
	private static boolean isGraphEnabled = false;

	private static int boardWidth = 1;
	private static int boardHeight = 1;

	private static int canvasW = CELL_PIXEL_SIZE;
	private static int canvasH = CELL_PIXEL_SIZE;
	private static boolean fullscreen = false;
	private static boolean initialized = false;

	public static void setEnabled(boolean e) {
		enabled = e;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setIsGraphEnabled(boolean newIsGraphEnabled) {
		isGraphEnabled = newIsGraphEnabled;
	}

	public static void toggleIsGraphEnabled() {
		setIsGraphEnabled(!isGraphEnabled);
	}

	public static boolean isGraphEnabled() {
		return isGraphEnabled;
	}

	public static void setFullscreen(boolean f) {
		fullscreen = f;
	}

	public static boolean isFullscreen() {
		return fullscreen;
	}

	// ------------------------------------------------------------------
	// Window / scaling
	// ------------------------------------------------------------------

	/**
	 * Sets up the drawing window for the given board. Call once before the game
	 * starts.
	 */
	public static void init(Board board) {
		if (!enabled)
			return;
		boardWidth = board.getWidth();
		boardHeight = board.getHeight();
		initialized = true;
		applyWindow();
	}

	/**
	 * Call when the active board changes; only rebuilds the window if the size
	 * differs.
	 */
	public static void setBoard(Board board) {
		if (!enabled || !initialized)
			return;
		if (board.getWidth() != boardWidth || board.getHeight() != boardHeight) {
			init(board);
		}
	}

	public static void toggleFullscreen() {
		if (!enabled || !initialized)
			return;
		fullscreen = !fullscreen;
		applyWindow();
	}

	/**
	 * Creates the canvas for eaither full screen or windowed
	 */
	private static void applyWindow() {
		if (fullscreen) {
			Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
			canvasW = screen.width;
			canvasH = screen.height;
		} else {
			canvasW = (boardWidth + 2 * WINDOW_MARGIN_CELLS) * CELL_PIXEL_SIZE;
			canvasH = (boardHeight + 2 * WINDOW_MARGIN_CELLS) * CELL_PIXEL_SIZE;
		}
		rebuildCanvas(canvasW, canvasH, fullscreen);
		applyScale();
	}

	/**
	 * Sets up the canvas for the title screen. Respects the fullscreen flag. The
	 * scale is 1 unit = 1 pixel, with the contentW x contentH area centered, so the
	 * title screen can keep drawing in its own pixel coordinates.
	 */
	public static void initTitleCanvas(int contentW, int contentH) {
		int w = contentW, h = contentH;
		if (fullscreen) {
			Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
			w = screen.width;
			h = screen.height;
		}
		rebuildCanvas(w, h, fullscreen);
		StdDraw.setXscale(contentW / 2.0 - w / 2.0, contentW / 2.0 + w / 2.0);
		StdDraw.setYscale(contentH / 2.0 - h / 2.0, contentH / 2.0 + h / 2.0);
	}

	/**
	 * Rebuilds StdDraw's window at the given pixel size, optionally as an
	 * undecorated fullscreen window.
	 */
	private static void rebuildCanvas(int w, int h, boolean fs) {
		GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
		Object oldFrame = getStdDrawField("frame");

		if (gd.getFullScreenWindow() != null) {
			gd.setFullScreenWindow(null);
		}

		// NOTE: setCanvasSize rebuilds the window and resets scale/buffering.
		StdDraw.setCanvasSize(w, h);
		StdDraw.enableDoubleBuffering();

		if (fs) {
			makeFrameFullscreen(gd);
		}

		Object newFrame = getStdDrawField("frame");
		if (oldFrame instanceof JFrame && oldFrame != newFrame) {
			((JFrame) oldFrame).dispose();
		}
		if (newFrame instanceof JFrame) {
			((JFrame) newFrame).toFront();
			((JFrame) newFrame).requestFocus();
		}
	}

	/**
	 * Keeps 1 unit = 1 cell = 50 pixels at any window size, with the board
	 * centered.
	 */
	private static void applyScale() {
		StdDraw.setXscale(centerX() - viewHalfWidth(), centerX() + viewHalfWidth());
		StdDraw.setYscale(centerY() - viewHalfHeight(), centerY() + viewHalfHeight());
	}
	
	/**
	 * Be able to get the JFrame used by the UI in order to be able to use things like {@code FontMetrics}.
	 * @return The JFrame used by the UI.
	 */
	public static JFrame getUiJFrame() {
		Object o = getStdDrawField("frame");
		if (!(o instanceof JFrame))
			return null;
		return (JFrame) o;
	}

	private static void makeFrameFullscreen(GraphicsDevice gd) {
		JFrame frame = getUiJFrame();
		frame.dispose(); // must be non-displayable to change decorations
		frame.setUndecorated(true);
		frame.pack();
		frame.setLocation(0, 0);
		frame.setVisible(true);
		if (gd.isFullScreenSupported()) {
			gd.setFullScreenWindow(frame);
		}
	}

	private static Object getStdDrawField(String name) {
		try {
			Field f = StdDraw.class.getDeclaredField(name);
			f.setAccessible(true);
			return f.get(null);
		} catch (Exception e) {
			return null;
		}
	}

	// Layout helpers used by the screens (all in cell coordinates)
	public static double centerX() {
		return (boardWidth - 1) / 2.0;
	}

	public static double centerY() {
		return (boardHeight - 1) / 2.0;
	}

	public static double viewHalfWidth() {
		return canvasW / (2.0 * CELL_PIXEL_SIZE);
	}

	public static double viewHalfHeight() {
		return canvasH / (2.0 * CELL_PIXEL_SIZE);
	}

	public static int boardPixelWidth() {
		return boardWidth * CELL_PIXEL_SIZE;
	}
	
	public static int canvasWidth() {
		return canvasW;
	}
	
	public static int canvasHeight() {
		return canvasH;
	}

	// ------------------------------------------------------------------
	// Game drawing
	// ------------------------------------------------------------------

	public static void drawBoard(Board board) {
		if (!enabled)
			return;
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

	/** Kept for compatibility; the drawing now lives in EndScreen. */
	public static void drawWinScreen() {
		EndScreen.draw(true, StdDraw.mouseX(), StdDraw.mouseY(), StdDraw.isMousePressed());
	}

	public static void drawLoseScreen() {
		EndScreen.draw(false, StdDraw.mouseX(), StdDraw.mouseY(), StdDraw.isMousePressed());
	}

	/**
	 * Draws the position graph on top of the board. Does not refresh the screen.
	 */
	private static void drawGraph(Board board) {
		if (!(enabled && isGraphEnabled)) {
			return;
		}

		SeparateChainingHashST<Point, ArrayList<Integer>> pointToOccupantVertices = new SeparateChainingHashST<>();

		Graph positionGraph = board.getPositionGraph();
		for (int i = 0; i < positionGraph.V(); i++) {
			Point currentPoint = Point.positionToMinPoint(board.getVertexToPosition(i));
			ArrayList<Integer> currentVertices = pointToOccupantVertices.get(currentPoint);
			if (currentVertices == null) {
				currentVertices = new ArrayList<>();
				pointToOccupantVertices.put(currentPoint, currentVertices);
			}
			currentVertices.add(i);
		}

		DoublePoint[] vertexToDoublePoint = new DoublePoint[positionGraph.V()];
		for (int i = 0; i < positionGraph.V(); i++) {
			Point currentPoint = Point.positionToMinPoint(board.getVertexToPosition(i));
			ArrayList<Integer> occupantVertices = pointToOccupantVertices.get(currentPoint);
			int maxOccupancy = occupantVertices.size();
			int width = (int) (Math.sqrt(maxOccupancy));
			double startX = (double) (currentPoint.x());
			double startY = board.getHeight() - 1 - ((double) (currentPoint.y()) + 0.1);
			double sizeX = 1 / (double) (width);
			double sizeY = (1 / (double) (width + 1)) - 0.2;
			for (int j = 0; j < maxOccupancy; j++) {
				double x = ((j % width) * sizeX) + startX;
				double y = ((int) (j / width) * sizeY) + startY;
				vertexToDoublePoint[occupantVertices.get(j)] = new DoublePoint(x, y);
			}
		}

		StdDraw.setPenColor(Color.BLUE);
		StdDraw.setPenRadius(0.005);
		for (int i = 0; i < positionGraph.V(); i++) {
			DoublePoint currentPoint = vertexToDoublePoint[i];
			for (Integer adjacentVertex : positionGraph.adj(i)) {
				DoublePoint adjacentPoint = vertexToDoublePoint[adjacentVertex];
				StdDraw.line(currentPoint.x, currentPoint.y, adjacentPoint.x, adjacentPoint.y);
			}
		}

		for (DoublePoint point : vertexToDoublePoint) {
			StdDraw.filledCircle(point.x, point.y, 0.1);
		}
		StdDraw.setPenRadius();
	}

	/**
	 * Pushes the finished frame to the window. Callers decide when a frame is done.
	 */
	public static void show() {
		StdDraw.show();
	}

	/**
	 * Draws board, block and graph without showing, so callers can add more layers.
	 */
	public static void drawGameLayers(Block block, Board board) {
		if (!enabled)
			return;
		drawBoard(board);
		drawBlock(block, board);
		drawGraph(board);
	}

	/** Draws a complete game frame and shows it. */
	public static void drawGame(Block block, Board board) {
		if (!enabled)
			return;
		drawGameLayers(block, board);
		show();
	}

	/**
	 * Lays a semi transparent dark tint over the whole window (used behind the
	 * pause menu).
	 */
	public static void drawDim() {
		if (!enabled)
			return;
		StdDraw.setPenColor(new Color(0, 0, 0, 110));
		StdDraw.filledRectangle(centerX(), centerY(), viewHalfWidth(), viewHalfHeight());
	}
}