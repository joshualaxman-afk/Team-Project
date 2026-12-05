package TeamProject;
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
}
