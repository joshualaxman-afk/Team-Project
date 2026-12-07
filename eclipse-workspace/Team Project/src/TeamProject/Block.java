package TeamProject;

import java.util.ArrayList;

import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.StdDraw;

/**
 * Represents the player-controlled block in the game.
 * A Block tracks its own position on the board and reacts to movement
 * by checking whether the move caused the player to win, lose, or keep playing.
 * @author joshualaxman + NathanPhillips
 */
public class Block {
	private Board board;   // The board this block is moving on (used to check fail/win tiles)
	private Position position;  // Position of the block in the grid (may cover 1 or 2 cells)
	private final Position startingPosition;
	
	/// Block animation.
	// For animation, the block can go through two different animations: One for movement, and one for a game over.
	// Since having a game over should be dramatic, it gets more screen time compared to movements, which are expected
	// to be swift by the user.
	//
	// For animations, the standard unit of time is the millisecond, as this is what StdDraw.pause() uses as well, 
	// therefore this choice of unit of time is for consistency.
	private static final long MOVEMENT_TIME_MILLISECONDS = 100;
	private static final long GAME_OVER_TIME_MILLISECONDS = 500;
	
	// These variables keep track of the progress a block has made on an animation. Since the block gets updated every
	// frame, we can't just keep redrawing it in the same function over the course of the animation. Since other stuff
	// happens in the game, we must update for one frame, exit the function, and leave to let others carry on with
	// their business.
	
	// The block doesn't always play an animation, so we need a way to keep track of that.
	private boolean isPlayingAnimation = false;
	
	// The block completes the animation after a certain course of time, we base this on the milliseconds elapsed since
	// the previous frame was drawn, and use it to advance the block through time. Keeping track of how many milliseconds
	// have elapsed is the primary job of this variable.
	private long millisecondsSinceAnimationStart = 0;
	
	// As is fundamental to animation, you get from point A to point B. Therefore, since this is for animation, we must
	// know our start and end places in order to be able to interpolate between them in a linear fashion. Since this is
	// a transition from one place to another, the suffix "Transition" is used.
	private Pair<Point> startPointTransition;
	private Pair<Point> endPointTransition;
	
	// Since there only is two types of animation that the block can do, a boolean can express which one to do.
	private boolean doGameOverAnimation = false;
	
	private static double linearInterp(double start, double end, double time) {
		
		// This will have better precision at endpoints.
		// NOTE: Derived from: start + time * (end - start).
		return start * (1 - time) + end * time;
	}
	
	private static DoublePoint linearInterp(DoublePoint start, DoublePoint end, double time) {
		return new DoublePoint(linearInterp(start.x, end.x, time), linearInterp(start.y, end.y, time));
	}
	
	/**
	 * Is the block in the middle of playing an animation?
	 * 
	 * @return Whether or not the block is in the middle of playing an animation.
	 */
	public boolean isPlayingAnimation() {
		return this.isPlayingAnimation();
	}
	
	/**
	 * {@code UI.drawBlock} has no clue about the internal animation state of the block, as such, in order to not draw
	 * the block when it shouldn't (For example, when the player wins/loses), we give this function in order to give them
	 * the ability of knowing whether or not the block should be drawn.
	 * 
	 * When the game over animation is being played, the player sees the block shrink down into nothingness as it falls
	 * into the void of doom. As such, it would not make much sense to see the block snap back to where it was as if 
	 * nothing happened once the game over animation is done.
	 * 
	 * @return Whether or not to draw the block.
	 */
	public boolean dontDrawBlock() {
		return !this.isPlayingAnimation && this.doGameOverAnimation;
	}
	
	/**
	 * Implementation has shown that {@code StdDraw.filledRectangle} can be difficult to work with, as it uses
	 * half of the width and height as information for how big it should draw the rectangle. I suspect this is done
	 * to keep consistency with drawing circles, which, while consistent, is farily strangle. As such, the block can
	 * export the information needed to call this function easily without getting weird looking results.
	 */
	public static record BlockDrawInfo(DoublePoint startPoint, DoublePoint halfSize) {
		
		/**
		 * In this program, the board text seen in {@code Board} is taken as the primary figure of authority for how
		 * the "correct" way to look at the board is. Because of this, the origin is at the top-left corner, which is
		 * upside down to how {@code StdDraw} views things. In order to fix this conflict, information on how to draw
		 * the block can be flipped vertically.
		 * 
		 * @param board
		 * @return Information to draw the block but flipped upside-down (Or right-side up depending on your perspective).
		 * Either way, it will flip the block vertically with respect to the board's height.
		 */
		public BlockDrawInfo flipFromBoard(Board board) {
			DoublePoint flipPoint = new DoublePoint(0, board.getHeight() - 1);
			return new BlockDrawInfo(flipPoint.subtract(this.startPoint()).abs(), this.halfSize());
		}
		
		/**
		 * Since block uses start and end points for the dimensions of the rectangle, this means that it is incompatible
		 * with how {@code StdDraw} views things, which is through position and size. In order to reconcile this, a way
		 * to convert start and end points into a size is provided.
		 * 
		 * @param startPoint
		 * @param endPoint
		 * @return The size needed to draw 
		 */
		public static DoublePoint startAndEndPointsToSize(DoublePoint startPoint, DoublePoint endPoint) {
			return new DoublePoint(
				Math.max(0.5, endPoint.x - startPoint.x), Math.max(0.5, endPoint.y - startPoint.y)
			);
		}
		
		/**
		 * This builds on {@code BlockDrawInfo.startAndEndPointsToSize} to provide a convenient way of plugging in a start
		 * and end point to get a BlockDrawInfo that can be passed into {@code StdDraw.filledRectangle}.
		 * 
		 * @param startPoint
		 * @param endPoint
		 * @return A {@code BlockDrawInfo} from a start and end point.
		 */
		public static BlockDrawInfo fromStartAndEndPoints(DoublePoint startPoint, DoublePoint endPoint) {
			DoublePoint newStartPoint = startPoint.add(endPoint.subtract(startPoint).divide(new DoublePoint(2)));
			DoublePoint halfSize = BlockDrawInfo.startAndEndPointsToSize(startPoint, endPoint);
			return new BlockDrawInfo(newStartPoint, halfSize);
		}
	}
	
	/**
	 * Since the block updates animation per frame, this means that, at each time it's updated, it will be transitioning
	 * between its previous position and next position. Since UI draws everything every frame, it will need to know how
	 * to draw the block on a particular frame.
	 * 
	 * @param board
	 * @return Information on how to the the block at a particular frame/point in time.
	 */
	public BlockDrawInfo getCurrentBlockDrawInfo(Board board) {
		if(!this.isPlayingAnimation) {
			Point[] points = this.position.points();
			return BlockDrawInfo.fromStartAndEndPoints(
				new DoublePoint(points[0]), 
				new DoublePoint(points[points.length - 1])
			).flipFromBoard(board);
		}
		
		double time = (double)(this.millisecondsSinceAnimationStart) / (
			this.doGameOverAnimation ? GAME_OVER_TIME_MILLISECONDS : MOVEMENT_TIME_MILLISECONDS
		);
		
		if(this.doGameOverAnimation) {
			return new BlockDrawInfo(
				linearInterp(
					new DoublePoint(startPointTransition.first()), new DoublePoint(endPointTransition.second()), time
				),
				
				linearInterp(
					BlockDrawInfo.startAndEndPointsToSize(
						new DoublePoint(startPointTransition.first()), new DoublePoint(endPointTransition.first())
					),
					
					new DoublePoint(0), time
				)
			).flipFromBoard(board);
		} else {
			return BlockDrawInfo.fromStartAndEndPoints(
				linearInterp(
					new DoublePoint(startPointTransition.first()), new DoublePoint(startPointTransition.second()), time
				),
				
				linearInterp(
					new DoublePoint(endPointTransition.first()), new DoublePoint(endPointTransition.second()), time
				)
			).flipFromBoard(board);
		}
	}
	
	private void playAnimationToPosition(Position newPosition) {
		Position oldPosition = this.position;
		this.position = newPosition;
		
		Point[] oldPositionPoints = oldPosition.points();
		Point[] newPositionPoints = newPosition.points();
		this.startPointTransition = new Pair<>(
			oldPositionPoints[0], 
			this.doGameOverAnimation ? newPositionPoints[newPositionPoints.length - 1] : newPositionPoints[0]
		);
		
		this.endPointTransition = new Pair<>(
			oldPositionPoints[oldPositionPoints.length - 1], newPositionPoints[newPositionPoints.length - 1]
		);	

		this.millisecondsSinceAnimationStart = 0;
		this.isPlayingAnimation = true;
	}
	
	
	
	/// Block construction.
	/**
	 * Creates a block at a starting position on the given board.
	 *
	 * @param pos the block's starting position
	 * @param board the board the block will move on
	 */
	public Block(Position position, Board board) {
		this.position = position;
		this.board = board;
		this.startingPosition = position;
	}
	
	/**
	 * Creates a block at the board's starting point.
	 *
	 * @param Board the board which the block will be in, starting at the board's starting point.
	 */
	public Block(Board board) {
		this(new Position(board.getStartingPoint()), board);
	}

	/**
	 * @return the block's current position (used by the UI to draw it)
	 */
	public Position getPosition() {
		return position;
	}
	
	/**
	 * @return The blocks starting position (When constructed).
	 */
	public Position getStartingPosition() {
		return this.startingPosition;
	}
	
	/// Block movement logic.
	private Queue<Direction> movementQueue = new Queue<>();
	
	// Public movement methods: each one just picks a direction and
	// delegates to the shared move() helper.
	/**
	 * Helper function to move up. Internally, this is just a thin wrapper around {@code Block.move}.
	 */
	public void moveUp() { 
		move(Direction.UP); 
	}
	
	/**
	 * Helper function to move down. Internally, this is just a thin wrapper around {@code Block.move}.
	 */
	public void moveDown() { 
		move(Direction.DOWN); 
	}
	
	/**
	 * Helper function to move left. Internally, this is just a thin wrapper around {@code Block.move}.
	 */
	public void moveLeft()  {
		move(Direction.LEFT); 
	}
	
	/**
	 * Helper function to move right. Internally, this is just a thin wrapper around {@code Block.move}.
	 */
	public void moveRight() {
		move(Direction.RIGHT); 
	}

	/**
	 * Moves the block one step in the given direction, then checks
	 * what that move resulted in.
	 *
	 * @param direction the direction to move
	 */
	public void move(Direction direction) {
		
		// Compute the new position (goToDirection returns the updated Position)
		this.movementQueue.enqueue(direction);
	}

	/**
	 * Checks the block's current position against the board and
	 * triggers the appropriate game outcome.
	 */
	public void checkState() {
		if(this.isPlayingAnimation) {
			return;
		}
		
		// Block fell off the board or onto an invalid tile: game lost
		if (board.isFailurePosition(position)) {
			Game.lostGame();
			return; // Stop here so we don't redraw the normal board over the lose screen
		}

		// Block is standing on the goal tile: game won
		if (board.isWinPosition(position)) {
			Game.wonGame();
			return; // Stop here so we don't redraw the normal board over the win screen
		}
	}
	
	/// Updating block state.
	/**
	 * Since testing code relies on the premise that it can check the blocks position without needing to go animate it.
	 * This provides a way for a test to send movements, and then see the result of them in order to compare it against
	 * an expected result.
	 */
	public void processMovementsWithoutAnimation() {
		while(!this.movementQueue.isEmpty()) {
			this.position = this.position.goToDirection(movementQueue.dequeue());
			this.checkState();
			if(this.board.isFailurePosition(this.position) || this.board.isWinPosition(this.position)) {
				break;
			}
		}
	}
	
	/**
	 * Since the block is animation-oriented, this is the driver function that carries that block's state, both
	 * game logic and animation, forward. And it will do so by a specified amount of milliseconds to advance the block
	 * by.
	 * 
	 * @param advanceMilliseconds
	 */
	public void advanceByMilliseconds(long advanceMilliseconds) {
		this.checkState();
		
		if(!this.movementQueue.isEmpty() && !this.isPlayingAnimation && !this.doGameOverAnimation) {
			Position nextPosition = this.position.goToDirection(movementQueue.dequeue());
			if(
				(this.board.isFailurePosition(nextPosition) || this.board.isWinPosition(nextPosition)) && 
				!this.doGameOverAnimation
			) {
				this.movementQueue = new Queue<>();
				this.doGameOverAnimation = true;
			}
			
			this.playAnimationToPosition(nextPosition);
		}
		
		if(this.isPlayingAnimation) {
			this.millisecondsSinceAnimationStart += advanceMilliseconds;
			if(
				(!this.doGameOverAnimation && this.millisecondsSinceAnimationStart >= MOVEMENT_TIME_MILLISECONDS) ||
				(this.doGameOverAnimation && this.millisecondsSinceAnimationStart >= GAME_OVER_TIME_MILLISECONDS)
			) {
				this.isPlayingAnimation = false;
			}
		}
	}
}
