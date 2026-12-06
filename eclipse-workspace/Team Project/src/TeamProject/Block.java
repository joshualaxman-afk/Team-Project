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
	private static final long MOVEMENT_TIME_MILLISECONDS = 100;
	private static final long GAME_OVER_TIME_MILLISECONDS = 500;
	private long millisecondsSinceAnimationStart = 0;
	private boolean isPlayingAnimation = false;
	private Pair<Point> startPointTransition;
	private Pair<Point> endPointTransition;
	private boolean doGameOverAnimation = false;
	
	private static double linearInterp(double start, double end, double time) {
		
		// This will have better precision at endpoints.
		// NOTE: Derived from: start + time * (end - start).
		return start * (1 - time) + end * time;
	}
	
	private static DoublePoint linearInterp(DoublePoint start, DoublePoint end, double time) {
		return new DoublePoint(linearInterp(start.x, end.x, time), linearInterp(start.y, end.y, time));
	}
	
	public boolean isPlayingAnimation() {
		return this.isPlayingAnimation();
	}
	
	public boolean dontDrawBlock() {
		return !this.isPlayingAnimation && this.doGameOverAnimation;
	}
	
	public static record BlockDrawInfo(DoublePoint startPoint, DoublePoint halfSize) {
		public BlockDrawInfo flipFromBoard(Board board) {
			DoublePoint flipPoint = new DoublePoint(0, board.getHeight() - 1);
			return new BlockDrawInfo(flipPoint.subtract(this.startPoint()).abs(), this.halfSize());
		}
		
		public static DoublePoint startAndEndPointsToSize(DoublePoint startPoint, DoublePoint endPoint) {
			return new DoublePoint(
				Math.max(0.5, endPoint.x - startPoint.x), Math.max(0.5, endPoint.y - startPoint.y)
			);
		}
		
		public static BlockDrawInfo fromStartAndEndPoints(DoublePoint startPoint, DoublePoint endPoint) {
			DoublePoint newStartPoint = startPoint.add(endPoint.subtract(startPoint).divide(new DoublePoint(2)));
			DoublePoint halfSize = BlockDrawInfo.startAndEndPointsToSize(startPoint, endPoint);
			return new BlockDrawInfo(newStartPoint, halfSize);
		}
	}
	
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
