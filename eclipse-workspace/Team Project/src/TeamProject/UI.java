package TeamProject;

import java.awt.Color;

import edu.princeton.cs.algs4.StdDraw;
/**
 * This is the class that draw the UI of the board
 * it uses StdDraw from algs4
 * @author joshualaxman + NathanPhillips
 */
public class UI {
	// When false, it won't draw the screen. Turned off for some testing.
	private static boolean enabled = true;
	
	// Size of one grid cell in pixels; the canvas is sized as (cells * CELL_PIXELS)
	private static final int CELL_PIXELS = 50;
	// Center of the board in drawing coordinates, used to place win/lose text
	private static double centerX, centerY;
	
	//Setter for enabled
    public static void setEnabled(boolean value) { enabled = value; }

    /**
     * Sets up the StdDraw canvas for the given board.
     * Call once before the game starts.
     *
     * @param board the board whose dimensions determine the canvas size
     */
    public static void init(Board board) {
    	if(!enabled) return;
        int w = board.getWidth();
        int h = board.getHeight();
        // Cells run from 0 to size-1, so the middle is (size-1)/2
        centerX = (w-1)/2.0;
        centerY = (h-1)/2.0;
        StdDraw.setCanvasSize(w * CELL_PIXELS, h * CELL_PIXELS);
        // Cell centers land on integer coordinates
        // (the -0.5 offset makes each cell span x-0.5 to x+0.5)
        StdDraw.setXscale(-0.5, w - 0.5);
        StdDraw.setYscale(-0.5, h - 0.5);
        StdDraw.enableDoubleBuffering(); // avoids flicker
    }

    /**
     * Draws one full frame: background, floor tiles, goal, and the player's block.
     * Everything is drawn off-screen and then flushed with show().
     *
     * @param block the player's block (supplies the cells to draw)
     * @param board the board (supplies floor tiles and goal location)
     */
    public static void drawBoard(Block block, Board board) {
    	if(!enabled) return;
        // Clearing to dark gray also provides the background behind the tiles
        StdDraw.clear(Color.DARK_GRAY);

        // Floor tiles
        StdDraw.setPenColor(Color.LIGHT_GRAY);
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                if (board.hasBlockAt(x, y)) {
                    StdDraw.filledSquare(x, y, 0.48); // <0.5 leaves a grid gap
                }
            }
        }

        // Goal tile (drawn in red; null-checked since a level may have no goal)
        Point win = board.getWinPoint();
        if (win != null) {
            StdDraw.setPenColor(Color.RED);
            StdDraw.filledSquare(win.x(), win.y(), 0.48);
        }

        // The player's block (1 or 2 cells), drawn slightly smaller than a tile
        // so the tile underneath is still visible around it
        StdDraw.setPenColor(Color.ORANGE);
        for (Point p : block.getPosition().points()) {
            StdDraw.filledSquare(p.x(), p.y(), 0.45);
        }

        // Make the finished frame visible (required with double buffering)
        StdDraw.show();
    }	
    
    /**
     * Fills the screen with magenta and shows "You Win".
     */
    public static void winScreen() {
    	if(!enabled) return;
    	StdDraw.setPenColor(Color.MAGENTA);
    	// Oversized square so it covers the whole canvas regardless of board size
    	StdDraw.filledSquare(0.5, 0.5, 8);
    	StdDraw.setPenColor(Color.white);
    	StdDraw.text(centerX, centerY, "You Win");
    	StdDraw.show();
    }
    
    /**
     * Fills the screen with red and shows "You Lose".
     */
    public static void loseScreen() {
    	if(!enabled) return;
    	StdDraw.setPenColor(Color.red);
    	// Oversized square so it covers the whole canvas regardless of board size
    	StdDraw.filledSquare(0.5, 0.5, 8);
    	StdDraw.setPenColor(Color.white);
    	StdDraw.text(centerX, centerY, "You Lose");
    	StdDraw.show();
    }
    
    /**
     * TODO: not implemented yet. Intended to display a title/start screen.
     */
    public static void titleScreen() {
    	
    }
    
    /**
     * TODO: not implemented yet. Intended to display a graph visualization
     * (likely of the solver's search states).
     */
    public static void graphScreen() {
    	
    }
}