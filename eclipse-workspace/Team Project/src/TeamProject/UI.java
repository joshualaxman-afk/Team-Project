package TeamProject;

import java.awt.Color;
import java.util.ArrayList;

import edu.princeton.cs.algs4.Graph;
import edu.princeton.cs.algs4.StdOut;
import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.SeparateChainingHashST;

public class UI {
	private static final int CELL_PIXEL_SIZE = 50;
	private static boolean enabled = true;
	private static boolean isGraphEnabled = true;
	
	public static void setEnabled(boolean e) {
		enabled = e;
	}

	public static void setIsGraphEnabled(boolean newIsGraphEnabled) {
		isGraphEnabled = newIsGraphEnabled;
	}

	public static void toggleIsGraphEnabled() {
		setIsGraphEnabled(!isGraphEnabled);
	}

	// Call once before the game starts
	public static void init(Board board) {
		if(!enabled) return;
		int width = board.getWidth();
		int height = board.getHeight();
		StdDraw.setCanvasSize(width * CELL_PIXEL_SIZE, height * CELL_PIXEL_SIZE);

		// Cell centers land on integer coordinates
		StdDraw.setXscale(-0.5, width - 0.5);
		StdDraw.setYscale(-0.5, height - 0.5);
		StdDraw.enableDoubleBuffering(); // Avoids flicker
	}

	public static void drawBoard(Block block, Board board) {
		if(!enabled) return;
		StdDraw.clear(Color.DARK_GRAY);

		// Floor tiles
		StdDraw.setPenColor(Color.LIGHT_GRAY);
		for (int y = 0; y < board.getHeight(); y++) {
			for (int x = 0; x < board.getWidth(); x++) {
				if (board.hasBlockAt(x, y)) {
					StdDraw.filledSquare(x, board.getHeight() - 1 - y, 0.48); // <0.5 leaves a grid gap
				}
			}
		}

		// Goal tile
		Point win = board.getWinPoint();
		if (win != null) {
			StdDraw.setPenColor(Color.RED);
			StdDraw.filledSquare(win.x(), board.getHeight() - 1 - win.y(), 0.48);
		}

		if(block != null) {
			// The player's block (1 or 2 cells)
			StdDraw.setPenColor(Color.ORANGE);
			for (Point p : block.getPosition().points()) {
				StdDraw.filledSquare(p.x(), board.getHeight() - 1 - p.y(), 0.45);
			}
		}
		
		drawGraph(board);
		StdDraw.show();
	}

	public static void drawWinScreen() {
		if(!enabled) return;
		StdDraw.setPenColor(Color.GREEN);
		StdDraw.filledSquare(0, 0, 1);
		StdDraw.show();
	}

	public static void drawLoseScreen() {
		if(!enabled) return;
		StdDraw.setPenColor(Color.RED);
		StdDraw.filledSquare(0, 0, 1);
		StdDraw.show();
	}
	
	private static class DoublePoint {
		public double x, y;
		public DoublePoint(double x, double y) {
			this.x = x;
			this.y = y;
		}
		
		@Override
		public String toString() {
			return String.format("%f, %f", this.x, this.y);
		}
	}
	
	// NOTE: This is separate from drawing the board (Or rest of the screen) in order to make this a toggleable option by the user.
	// NOTE: Will not refresh screen, that needs to be done by the caller.
	private static void drawGraph(Board board) {
		if(!(enabled && isGraphEnabled)) return;
		SeparateChainingHashST<Point, ArrayList<Integer>> pointToOccupantVertices = new SeparateChainingHashST<>();
		
		/// The movement logic of the game makes it so that, even in one place, multiple positions can exist, as such, they
		/// need space to fit in the board for the graph.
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
    	DoublePoint[] vertexToDoublePoint = new DoublePoint[positionGraph.V()];
    	for(int i = 0; i < positionGraph.V(); i++) {
    		Point currentPoint = Point.positionToMinPoint(board.getVertexToPosition(i));
    		ArrayList<Integer> occupantVertices = pointToOccupantVertices.get(currentPoint);
    		int maxOccupancy = occupantVertices.size();
    		int width = (int)(Math.sqrt(maxOccupancy));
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
}