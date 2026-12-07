package TeamProject;

import edu.princeton.cs.algs4.StdDraw;

/**
 * Entry point and game controller. Owns the level state, the main loop and the
 * gameplay key handling, and hands each frame to whichever Screen is active.
 *
 * @author joshualaxman + NathanPhillips
 */
public class Game {
	static final int GAME_ADVANCE_TIME_MILLISECONDS = 20;

	// Screens (created once, switched with setScreen)
	public static final Screen PLAY = new PlayScreen();
	public static final Screen PAUSE = new PauseScreen();
	private static Screen current = PLAY;

	private static boolean gameOver = false;
	private static boolean won = false;

	public static boolean isGameOver() {
		return gameOver;
	}

	public static boolean hasWon() {
		return gameOver && won;
	}

	public static boolean hasLost() {
		return gameOver && !won;
	}

	// Levels that the player can select.
	public final static Board[] boards = {
			new Board('#', 'S', 'G', "###      ", "#S#      ", "#######  ", " ########", "    ##G  "),

			new Board('#', 'S', 'G', "   ######", " #### ## ", "##  # ###", "##### ###", "S ### ##G"),

			new Board('#', 'S', 'G', "    #####", "### ## ##", "###### ##", "#    # ##", "S  G#####") };

	private static Block block;
	private static Board board;
	private static int currentBoardIndex = 0;

	public static Block getBlock() {
		return block;
	}

	public static Board getBoard() {
		return board;
	}

	/**
	 * This is the entry point of the program, being a thin wrapper around {@code Game.startGame}.
	 * @param args
	 */
	public static void main(String[] args) {
		startGame();
	}

	/**
	 * Get the game started, called by the entry point of the program: {@code Game.main}.
	 */
	public static void startGame() {
		UI.setFullscreen(false);
		TitleScreen.show();
		currentBoardIndex = 0;
		reset();
		UI.init(board);

		boolean wasMouseDown = false;
		while (true) {
			double mx = StdDraw.mouseX();
			double my = StdDraw.mouseY();
			boolean mouseDown = StdDraw.isMousePressed();
			boolean clicked = mouseDown && !wasMouseDown; // true only on the frame the button goes down
			wasMouseDown = mouseDown;

			current.update(mx, my, clicked);

			if (StdDraw.hasNextKeyTyped()) {
				handleKey(StdDraw.nextKeyTyped());
			}

			StdDraw.pause(GAME_ADVANCE_TIME_MILLISECONDS);
		}
	}

	/**
	 * Routes a key press: fullscreen works everywhere, gameplay keys on the play
	 * screen, the rest go to the active menu.
	 */
	private static void handleKey(char key) {
		if (key == 'f') {
			UI.toggleFullscreen();
			current.onWindowChanged();
		} else if (current == PLAY) {
			handlePlayKey(key);
		} else {
			current.keyTyped(key);
		}
	}

	/**
	 * Gameplay keys: movement, solver, graph toggle, restart, level change and
	 * opening the pause menu.
	 * 
	 * @param key is the key that was pressed
	 */
	private static void handlePlayKey(char key) {
		if (key == 27 || key == 'm') { // Esc or M
			setScreen(PAUSE);
			return;
		}

		if (!gameOver) {
			switch (key) {
			case 'w': {
				block.moveUp();
			}
				break;
			case 's': {
				block.moveDown();
			}
				break;
			case 'a': {
				block.moveLeft();
			}
				break;
			case 'd': {
				block.moveRight();
			}
				break;

			case 'l': {
				solveLevel();
			}
				break;

			default: {
			}
				break;
			}
		}

		switch (key) {
		case 'g': {
			UI.toggleIsGraphEnabled();
		}
			break;
		case 'r': {
			reset();
		}
			break;
		case 'n': {
			changeLevel(1);
		}
			break;
		case 'p': {
			changeLevel(-1);
		}
			break;
		default: {
		}
			break;
		}
	}


	/** Switches the active screen. */
	public static void setScreen(Screen screen) {
		current = screen;
		current.onEnter();
	}

	/** Moves to the next (+1) or previous (-1) level, wrapping around. */
	public static void changeLevel(int delta) {
		currentBoardIndex = Math.floorMod(currentBoardIndex + delta, boards.length);
		reset();
	}
	
	/** Move the block in a way that solves the level */
	public static void solveLevel() {
		for (Direction direction : board.solveBoard(block.getPosition())) {
			block.move(direction);
		}
	}

	/**
	 * Resets game state and returns to the play screen. Also used between tests.
	 */
	public static void reset() {
		gameOver = false;
		won = false;
		board = boards[currentBoardIndex];
		block = new Block(board);
		current = PLAY;
		UI.setBoard(board); // resizes the window only if this level's dimensions differ
	}

	/** Called by Block when it moves onto an invalid tile. */
	public static void lostGame() {
		gameOver = true;
		won = false;
		UI.drawLoseScreen();
	}

	/** Called by Block when it reaches the goal. */
	public static void wonGame() {
		gameOver = true;
		won = true;
		UI.drawWinScreen();
	}
}