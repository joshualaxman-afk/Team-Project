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
	private static Board board;
	private static Block block;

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

	public static void main(String[] args) {
		startGame();
	}

	/**
	 * Builds the level, draws it, and runs the game loop until the player wins or
	 * loses.
	 */
	private static void startGame() {
		reset();

		// Set up the StdDraw canvas for this board's dimensions, then draw the first
		// frame
		UI.init(board);
		UI.drawBoard(block, board);
		// Main loop: poll for keyboard input until the game ends

		while (true) {
			if (StdDraw.hasNextKeyTyped() && !gameOver) {
				// WASD controls: each key moves the block one step
				switch (StdDraw.nextKeyTyped()) {
				case 'w' -> block.moveUp();
				case 's' -> block.moveDown();
				case 'a' -> block.moveLeft();
				case 'd' -> block.moveRight();
				case 'e' -> showSolvedBoard();
				case 'r' -> reset();
				}

			}
			if (StdDraw.hasNextKeyTyped()) {
				// WASD controls: each key moves the block one step
				switch (StdDraw.nextKeyTyped()) {
				case 'e' -> showSolvedBoard();
				case 'r' -> reset();
				}

			}
			// Short pause so the loop doesn't hog the CPU
			StdDraw.pause(20);
		}
	}

	/**
	 * Displays the solution to the solver
	 * 
	 * @param board is the board
	 * @param block is the block
	 */
	public static void showSolvedBoard() {
		reset();
		block.setIsSolution(true);
		UI.drawGraph(board);
		ArrayList<Direction> solution = board.solveBoard(block.getStartingPosition());
		// Direction[] solution = {
		// Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT,
		// Direction.RIGHT, Direction.RIGHT, Direction.UP};
		StdOut.println(solution);
		for (Direction direction : solution) {
			block.move(direction);
			StdDraw.pause(300);
		}
	}

	/**
	 * Resets game state, used before a restart and between tests.
	 */
	public static void reset() {
		// Level layout: '#' is a floor tile, 'G' is the goal, spaces are empty
		String[] level = { 
				"###      ",
				"###      ", 
				"#######  ", 
				" ########", 
				"    ##G  " };

		board = new Board(level, '#', 'G');
		// Place the block at its starting position (1, 1)
		block = new Block(new Position(1, 1), board);
		gameOver = false;
		won = false;
		lost = false;
		UI.drawBoard(block, board);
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
