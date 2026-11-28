package TeamProject;
/**
 * Represents the player-controlled block in the game.
 * A Block tracks its own position on the board and reacts to movement
 * by checking whether the move caused the player to win, lose, or keep playing.
 * @author joshualaxman + NathanPhillips
 */
public class Block {
	Board board;   // The board this block is moving on (used to check fail/win tiles)
	Position pos;  // Position of the block in the grid (may cover 1 or 2 cells)

	/**
	 * Creates a block at a starting position on the given board.
	 *
	 * @param pos the block's starting position
	 * @param board the board the block will move on
	 */
	public Block(Position pos, Board board) {
		this.pos = pos;
		this.board = board;
	}

	/**
	 * @return the block's current position (used by the UI to draw it)
	 */
	public Position getPosition() {
		return pos;
	}

	// Public movement methods: each one just picks a direction and
	// delegates to the shared move() helper.
	public void moveUp()    { move(Direction.UP); }
	public void moveDown()  { move(Direction.DOWN); }
	public void moveLeft()  { move(Direction.LEFT); }
	public void moveRight() { move(Direction.RIGHT); }

	/**
	 * Moves the block one step in the given direction, then checks
	 * what that move resulted in.
	 *
	 * @param direction the direction to move
	 */
	private void move(Direction direction) {
		// Compute the new position (goToDirection returns the updated Position)
		this.pos = this.pos.goToDirection(direction);
		// See if the new position is a loss, a win, or just a normal move
		checkState();
	}

	/**
	 * Checks the block's current position against the board and
	 * triggers the appropriate game outcome.
	 */
	private void checkState() {
		// Block fell off the board or onto an invalid tile: game lost
		if (board.isFailurePosition(pos)) {
			Game.lostGame();
			return; // Stop here so we don't redraw the normal board over the lose screen
		}

		// Block is standing on the goal tile: game won
		if (board.isWinPosition(pos)) {
			Game.wonGame();
			return; // Stop here so we don't redraw the normal board over the win screen
		}

		// Neither won nor lost: redraw the board with the block's new position
		UI.drawBoard(this, board);
	}
}
