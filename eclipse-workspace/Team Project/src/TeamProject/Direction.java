package TeamProject;

import java.util.InputMismatchException;

/**
 * This is an enum used to determine the direction the block wants to move
 * @author NathanPhillips
 */
public enum Direction {
	UP, DOWN, LEFT, RIGHT;
	
	private static final Direction[] flippedDirectionLookup = {
		DOWN,
		UP,
		RIGHT,
		LEFT
	};
	/**
	 * This method returns an inverse of the Direction enum since it is ordinal
	 * @return a flipped Direction array
	 */
	public Direction flip() {
		return flippedDirectionLookup[this.ordinal()];
	}
	
	public static char directionToLetterShorthand(Direction direction) {
		return switch(direction) {
		case Direction.UP -> 'W';
		case Direction.DOWN -> 'S';
		case Direction.LEFT -> 'A';
		case Direction.RIGHT -> 'D';
		};
	}
	
	public static Direction letterShorthandToDirection(char letterShorthand) throws InputMismatchException {
		return switch(letterShorthand) {
		case 'W' -> Direction.UP;
		case 'S' -> Direction.DOWN;
		case 'A' -> Direction.LEFT;
		case 'D' -> Direction.RIGHT;
		default -> throw new InputMismatchException("Oops! What you put in for at least one of your input characters wasn't WASD.");
		};
	}
}
