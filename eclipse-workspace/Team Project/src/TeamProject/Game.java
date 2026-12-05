package TeamProject;

import edu.princeton.cs.algs4.StdOut;

import java.util.ArrayList;

import edu.princeton.cs.algs4.StdDraw;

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
		return gameOver && won;
	}

	public static boolean hasLost() {
		return gameOver && !won;
	}
	
	public final static Board[] boards = {
		new Board('#', 'S', 'G', 
				"###      ", 
				"#S#      ", 
				"#######  ", 
				" ########", 
				"    ##G  " ),
		
		new Board('#', 'S', 'G',
				"   ######",
				" #### ## ",
				"##  # ###",
				"##### ###",
				"S ### ##G"),
		
		new Board('#', 'S', 'G',
				"    #####",
				"### ## ##",
				"###### ##",
				"#    # ##",
				"S  G#####")
	};


	private static Block block;
	private static Board board;
	private static int currentBoardIndex = 0;

	public static void main(String[] args) {
		startGame();
	}
	/**
	 * Builds the level, draws it, and runs the game loop until the player wins or
	 * loses.
	 */
	private static void startGame() {
		TitleScreen.show();   
		currentBoardIndex = 0;
		reset();

		// Set up the StdDraw canvas for this board's dimensions, then draw the first
		// frame
		UI.init(board);
		UI.drawBoard(block, board);
		// Main loop: poll for keyboard input until the game ends

		while (true) {
			if (StdDraw.hasNextKeyTyped()) {
				char nextKey = StdDraw.nextKeyTyped();
				if(!gameOver) {
					switch (nextKey) {

					// WASD controls: each key moves the block one step
					case 'w': { block.moveUp(); } break;
					case 's': { block.moveDown(); } break;
					case 'a': { block.moveLeft(); } break;
					case 'd': { block.moveRight(); } break;

					// Solver: solve game for player.
					case 'l':  {
						for(Direction direction : board.solveBoard(block.getPosition())) {
							block.move(direction);
							StdDraw.pause(300);
						}
					} break;

					default: {} break;
					}
				}

				switch(nextKey) {

				// Toggle graph visibility.
				case 'g': { 
					UI.toggleIsGraphEnabled();
					UI.drawBoard(block, board);
				} break;

				// Reset the game.
				case 'r': {
					reset(); 
					UI.drawBoard(block, board);
				} break;
				
				// Select previous/next level.
				case 'n': // Fallthrough.
				case 'p': // "Fallthrough" (Not really). 
				{
					currentBoardIndex += nextKey == 'n' ? 1 : -1;
					if(currentBoardIndex >= boards.length) {
						currentBoardIndex = 0;
					}
					
					if(currentBoardIndex < 0) {
						currentBoardIndex = boards.length - 1;
					}
					
					reset();
					UI.drawBoard(block, board);
				} break;

				default: {} break;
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
		// Level layout: '#' is a floor tile, 'G' is the goal, spaces are empty

		gameOver = false;
		won = false;
		board = boards[currentBoardIndex];
		block = new Block(board);
		UI.drawBoard(block, board);
	}

	/**
	 * Called by Block when it moves onto an invalid tile. Ends the game and shows
	 * the lose screen.
	 */
	public static void lostGame() {
		gameOver = true; // Stops the main loop
		won = false;
		UI.playFallAnimation(block, board);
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
