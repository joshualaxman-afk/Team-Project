package TeamProject;

import java.util.ArrayList;

import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.StdOut;

/**
 * Entry point and game controller. Sets up the level, runs the main input loop,
 * and handles the win/lose outcomes triggered by the Block.
 * 
 * @author joshualaxman + NathanPhillips
 */
public class Game {
	// Set to true when the player wins or loses; stops the main loop
	private static boolean gameOver = false;
	private static boolean won = false; // true only if the game ended in a win
	private static boolean lost = false; // true only if the game ended in a loss

	// Getters and setter for testing
	public static boolean isGameOver() {
		return gameOver;
	}

	public static boolean hasWon() {
		return won;
	}

	public static boolean hasLost() {
		return lost;
	}
	
	public final static Board[] boards = {
		new Board('#', 'S', 'G', 
				"###      ", 
				"#S#      ", 
				"#######  ", 
				" ########", 
				"    ##G  " )
	};

	private static Block block;
	private static Board board;

	public static void main(String[] args) {
		startGame();
	}

	/**
	 * Builds the level, draws it, and runs the game loop until the player wins or
	 * loses.
	 */
	private static void startGame() {
		// Level layout: '#' is a floor tile, 'G' is the goal, spaces are empty
		board = boards[0];
		// Place the block at its starting position (1, 1)
		Block block = new Block(board);

		// Set up the StdDraw canvas for this board's dimensions, then draw the first
		// frame
		UI.init(board);

		// Main loop: poll for keyboard input until the game ends
		UI.drawBoard(block, board);
		UI.drawGraph(board);
		ArrayList<Direction> solution = board.solveBoard(block.getStartingPosition());
		//Direction[] solution = { 
		//Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP};
		StdOut.println(solution);
		for (Direction direction : solution) {
			block.move(direction);
			StdDraw.pause(300);
		}
		while (!gameOver) {
			if (StdDraw.hasNextKeyTyped()) {
				// WASD controls: each key moves the block one step
				switch (StdDraw.nextKeyTyped()) {
				case 'w' -> block.moveUp();
				case 's' -> block.moveDown();
				case 'a' -> block.moveLeft();
				case 'd' -> block.moveRight();
				}
			}
			// Short pause so the loop doesn't hog the CPU
			StdDraw.pause(20);
		}
	}

	/**
	 * Resets game state, used before a restart and between tests.
	 */
	public static void reset() {
		gameOver = false;
		won = false;
		lost = false;
	}

	/**
	 * Called by Block when it moves onto an invalid tile. Ends the game and shows
	 * the lose screen.
	 */
	public static void lostGame() {
		gameOver = true; // Stops the main loop
		lost = true;
		UI.drawLoseScreen();
	}

	/**
	 * Called by Block when it reaches the goal. Ends the game and shows the win
	 * screen.
	 */
	public static void wonGame() {
		gameOver = true; // Stops the main loop
		won = true;
		UI.drawWinScreen();
	}

}
