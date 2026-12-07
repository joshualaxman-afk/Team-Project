package TeamProject.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import TeamProject.Block;
import TeamProject.Board;
import TeamProject.Game;
import TeamProject.Point;
import TeamProject.Position;
import TeamProject.UI;

/**
 * Tests for Block movement and win/lose detection.
 *
 * Board used (6x6, '#' = floor, 'G' = goal at (5,5)). Coordinates are (x, y)
 * and UP means +y, matching Position's offset table.
 * @author joshualaxman
 */
class BlockTest {
	private Board board;

	@BeforeEach
	void setUp() {
		UI.setEnabled(false);
		String[] level = {
			"S#####",
			"######",
			"######",
			"######",
			"######",
			"#####G"
		};
		board = new Board(level, '#', 'S', 'G');
		Game.reset(); // static state would otherwise leak between tests
	}
	
	
	private boolean lost() {
		return Game.hasLost();
	}

	private boolean won() {
		return Game.hasWon();
	}

	private Block blockAt(Position pos) {
		return new Block(pos, board);
	}

	// ---------- construction ----------

	@Test
	void getPositionReturnsStartingPosition() {
		Position start = new Position(2, 2);
		Block block = blockAt(start);
		assertSame(start, block.getPosition());
	}

	// ---------- upright -> lying ----------

	@Test
	void uprightMoveUpLiesVertically() {
		Block block = blockAt(new Position(2, 2));
		block.moveUp();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 0), new Point(2, 1) }, block.getPosition().points());
		assertFalse(lost());
		assertFalse(won());
	}

	@Test
	void uprightMoveDownLiesVertically() {
		Block block = blockAt(new Position(2, 2));
		block.moveDown();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 3), new Point(2, 4) }, block.getPosition().points());
		assertFalse(lost());
	}

	@Test
	void uprightMoveLeftLiesHorizontally() {
		Block block = blockAt(new Position(2, 2));
		block.moveLeft();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(0, 2), new Point(1, 2) }, block.getPosition().points());
		assertFalse(lost());
	}

	@Test
	void uprightMoveRightLiesHorizontally() {
		Block block = blockAt(new Position(2, 2));
		block.moveRight();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(3, 2), new Point(4, 2) }, block.getPosition().points());
		assertFalse(lost());
	}

	// ---------- lying -> upright / sliding ----------

	@Test
	void horizontalBlockMoveRightStandsUp() {
		Block block = blockAt(new Position(2, 2, 3, 2));
		block.moveRight();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(4, 2) }, block.getPosition().points());
	}

	@Test
	void horizontalBlockMoveLeftStandsUp() {
		Block block = blockAt(new Position(2, 2, 3, 2));
		block.moveLeft();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(1, 2) }, block.getPosition().points());
	}

	@Test
	void horizontalBlockMoveUpSlides() {
		Block block = blockAt(new Position(2, 2, 3, 2));
		block.moveUp();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 1), new Point(3, 1) }, block.getPosition().points());
	}

	@Test
	void horizontalBlockMoveDownSlides() {
		Block block = blockAt(new Position(2, 2, 3, 2));
		block.moveDown();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 3), new Point(3, 3) }, block.getPosition().points());
	}

	@Test
	void verticalBlockMoveUpStandsUp() {
		Block block = blockAt(new Position(2, 2, 2, 3));
		block.moveUp();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 1) }, block.getPosition().points());
	}

	@Test
	void verticalBlockMoveDownStandsUp() {
		Block block = blockAt(new Position(2, 2, 2, 3));
		block.moveDown();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 4) }, block.getPosition().points());
	}

	@Test
	void verticalBlockMoveLeftSlides() {
		Block block = blockAt(new Position(2, 2, 2, 3));
		block.moveLeft();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(1, 2), new Point(1, 3) }, block.getPosition().points());
	}

	@Test
	void verticalBlockMoveRightSlides() {
		Block block = blockAt(new Position(2, 2, 2, 3));
		block.moveRight();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(3, 2), new Point(3, 3) }, block.getPosition().points());
	}

	// ---------- round trips ----------

	@Test
	void upThenDownReturnsToStart() {
		Block block = blockAt(new Position(2, 2));
		block.moveUp();
		block.moveDown();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 2) }, block.getPosition().points());
	}

	@Test
	void rightThenLeftReturnsToStart() {
		Block block = blockAt(new Position(2, 2));
		block.moveRight();
		block.moveLeft();
		block.processMovementsWithoutAnimation();
		assertArrayEquals(new Point[] { new Point(2, 2) }, block.getPosition().points());
	}

	// ---------- losing ----------

	@Test
	void fallingOffLeftEdgeLoses() {
		Block block = blockAt(new Position(0, 2));
		block.moveLeft(); // lands on (-1,2) and (-2,2)
		block.processMovementsWithoutAnimation();
		assertTrue(lost());
		assertFalse(won());
	}

	@Test
	void fallingOffBottomEdgeLoses() {
		Block block = blockAt(new Position(2, 1));
		block.moveUp(); // lands on (2,0) and (2,-1)
		block.processMovementsWithoutAnimation();
		assertTrue(lost());
	}

	@Test
	void oneCellOverEdgeStillLoses() {
		// Lying block with only one end hanging off the board
		Block block = blockAt(new Position(4, 2));
		block.moveRight(); // lands on (5,2) and (6,2); x=6 is out of bounds
		block.processMovementsWithoutAnimation();
		assertTrue(lost());
	}

	@Test
	void landingOnEmptyGapLoses() {
		String[] level = { 
				"####G",
				"#####",
				"## ##",
				"#####",
				"S####" };
		board = new Board(level, '#', 'S', 'G');
		Block block = blockAt(new Position(0, 2));
		block.moveRight(); // lands on (1,2) and (2,2); (2,2) is a gap
		block.processMovementsWithoutAnimation();
		assertTrue(lost());
	}

	// ---------- winning ----------

	@Test
	void verticalBlockStandingOnGoalWins() {
		Block block = blockAt(new Position(5, 3, 5, 4));
		block.moveDown(); // stands up on (5,5), the goal
		block.processMovementsWithoutAnimation();
		assertTrue(won());
		assertFalse(lost());
	}

	@Test
	void horizontalBlockStandingOnGoalWins() {
		Block block = blockAt(new Position(3, 5, 4, 5));
		block.moveRight(); // stands up on (5,5), the goal
		block.processMovementsWithoutAnimation();
		assertTrue(won());
		assertFalse(lost());
	}

	@Test
	void lyingOnGoalDoesNotWinOrLose() {
	    // Upright at (5,3), rolling up lies across (5,4) and (5,5).
	    // (5,5) is the goal, (5,4) is floor, so the block is supported but not upright.
	    Block block = blockAt(new Position(5, 3));
	    block.moveUp();
	    block.processMovementsWithoutAnimation();
	    assertFalse(won());
	    assertFalse(lost());
	}

	@Test
	void normalMoveDoesNotWinOrLose() {
		Block block = blockAt(new Position(2, 2));
		block.moveUp();
		assertFalse(won());
		assertFalse(lost());
	}
}