package TeamProject.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.InputMismatchException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import TeamProject.Board;
import TeamProject.Direction;
import TeamProject.Game;
import TeamProject.Point;
import TeamProject.Position;

/**
 * Tests for Board: parsing, dimensions, tile lookup, and win/fail detection.
 *
 * Main level (3x3), coordinates are (x, y) and row 0 is the first string:
 *   y=0:  # # #
 *   y=1:  # G #     goal at (1,1)
 *   y=2:  #   #     gap (no floor) at (1,2)
 *   @author joshualaxman
 */
class BoardTest {

	private Board board;

	@BeforeEach
	void setUp() {
		board = new Board('#', 'S', 'G',
				"###",
				"#G#",
				"S #");
	}

	// ---------- dimensions ----------

	@Test
	void widthAndHeightMatchLevel() {
		assertEquals(3, board.getWidth());
		assertEquals(3, board.getHeight());
	}
	
	private Board ragged = new Board(new String[] { "SG#", "#", "#####" }, '#', 'S', 'G');

	@Test
	void widthUsesLongestLine() {
		assertEquals(5, ragged.getWidth());
		assertEquals(3, ragged.getHeight());
	}

	@Test
	void shortLinesArePaddedWithNoFloor() {
		assertTrue(ragged.hasBlockAt(0, 1));
		assertFalse(ragged.hasBlockAt(1, 1));
		assertFalse(ragged.hasBlockAt(4, 1));
	}

	// ---------- goal ----------

	@Test
	void goalPointIsFound() {
		assertEquals(new Point(1, 1), board.getWinPoint());
	}

	@Test
	void customCharactersAreRespected() {
		Board custom = new Board(new String[] { "PXX", "XWX" }, 'X', 'P', 'W');
		assertTrue(custom.hasBlockAt(0, 0));
		assertEquals(new Point(0, 0), custom.getStartingPoint());
		assertEquals(new Point(1, 1), custom.getWinPoint());
	}

	// ---------- hasBlockAt ----------

	@Test
	void floorTileHasBlock() {
		assertTrue(board.hasBlockAt(0, 0));
		assertTrue(board.hasBlockAt(2, 2));
	}

	@Test
	void spaceHasNoBlock() {
		assertFalse(board.hasBlockAt(1, 2));
	}

	@Test
	void goalCellCountsAsSupported() {
		// Your updated hasBlockAt returns true for the goal cell
		assertTrue(board.hasBlockAt(1, 1));
	}

	@Test
	void outOfBoundsHasNoBlock() {
		assertFalse(board.hasBlockAt(-1, 0));
		assertFalse(board.hasBlockAt(0, -1));
		assertFalse(board.hasBlockAt(3, 0));
		assertFalse(board.hasBlockAt(0, 3));
		assertFalse(board.hasBlockAt(-5, 10));
	}

	@Test
	void hasBlockAtPointMatchesCoordinateOverload() {
		for (int y = -1; y <= 3; y++) {
			for (int x = -1; x <= 3; x++) {
				assertEquals(board.hasBlockAt(x, y), board.hasBlockAt(new Point(x, y)),
						"mismatch at (" + x + "," + y + ")");
			}
		}
	}

	@Test
	void hasBlockAtWorksWhenThereIsNoGoal() {
		// Regression: A null startingPoint/winPoint needs to throw an InputMismatchException.
		assertThrows(InputMismatchException.class, () -> { new Board(new String[] { "# #" }, '#', 'S', 'G'); });
	}

	// ---------- point/grid constructor ----------

	@Test
	void gridConstructorStoresGoalAndTiles() {
		boolean[][] grid = {
			{ true, true },
			{ true, false }
		};
		Board b = new Board(new Point(0, 0), new Point(1, 1), grid);
		assertEquals(2, b.getWidth());
		assertEquals(2, b.getHeight());
		assertEquals(new Point(1, 1), b.getWinPoint());
		assertTrue(b.hasBlockAt(0, 0));
		assertTrue(b.hasBlockAt(1, 1)); // goal counts as supported
	}

	// ---------- isWinPosition ----------

	@Test
	void uprightOnGoalIsWin() {
		assertTrue(board.isWinPosition(new Position(1, 1)));
	}

	@Test
	void uprightElsewhereIsNotWin() {
		assertFalse(board.isWinPosition(new Position(0, 0)));
	}

	@Test
	void lyingAcrossGoalIsNotWin() {
		assertFalse(board.isWinPosition(new Position(1, 1, 1, 0)));
		assertFalse(board.isWinPosition(new Position(0, 1, 1, 1)));
	}

	@Test
	void noGoalMeansNoWin() {
		assertThrows(InputMismatchException.class, () -> { new Board(new String[] { "###" }, '#', 'S', 'G'); });
	}

	// ---------- isFailurePosition ----------

	@Test
	void uprightOnFloorIsSafe() {
		assertFalse(board.isFailurePosition(new Position(0, 0)));
	}

	@Test
	void uprightOnGapFails() {
		assertTrue(board.isFailurePosition(new Position(1, 2)));
	}

	@Test
	void uprightOutOfBoundsFails() {
		assertTrue(board.isFailurePosition(new Position(-1, 0)));
		assertTrue(board.isFailurePosition(new Position(3, 0)));
	}

	@Test
	void uprightOnGoalIsNotFailure() {
		assertFalse(board.isFailurePosition(new Position(1, 1)));
	}

	@Test
	void lyingOnTwoFloorTilesIsSafe() {
		assertFalse(board.isFailurePosition(new Position(0, 0, 1, 0)));
	}

	@Test
	void lyingWithOneEndOffBoardFails() {
		assertTrue(board.isFailurePosition(new Position(2, 0, 3, 0)));
	}

	@Test
	void lyingWithOneEndOnGapFails() {
		assertTrue(board.isFailurePosition(new Position(0, 2, 1, 2)));
	}

	@Test
	void lyingAcrossGoalAndFloorIsSafe() {
		// Goal is not a win when lying, and the floor cell supports the block
		assertFalse(board.isFailurePosition(new Position(1, 0, 1, 1)));
	}

	@Test
	void lyingAcrossGoalAndGapFails() {
		assertTrue(board.isFailurePosition(new Position(1, 1, 1, 2)));
	}

	@Test
	void everythingFailsOnBoardWithNoFloor() {
		Board empty = new Board(new String[] { "   ", " GS" }, '#', 'S', 'G');
		assertTrue(empty.isFailurePosition(new Position(0, 0)));
		assertTrue(empty.isFailurePosition(new Position(0, 0, 1, 0)));
	}

	private record SolutionFromPosition(int boardIndex, Direction[] directions, Position startingPosition) {}
	private void testBoardSolution(SolutionFromPosition solution) {
		assertArrayEquals(
			Game.boards[solution.boardIndex()].solveBoard(solution.startingPosition()).toArray(), 
			solution.directions()
		);
	}
	
	/*private void testBoardSolution(String[] lines, Direction[] solution) {
		testBoardSolution(new Board(lines, '#', 'G', 'S'), solution);
	}*/
	
	private Direction[] compactStringToDirections(String input) {
		Direction[] result = new Direction[input.length()];
		for(int i = 0; i < input.length(); i++) {
			result[i] = Direction.letterShorthandToDirection(input.charAt(i));
		}
		
		return result;
	}
	
	@Test
	void testGameBoards() {
		SolutionFromPosition[] solutionFromPositions = {
			new SolutionFromPosition(0, compactStringToDirections("SDDDDDS"), new Position(1, 1)),
			new SolutionFromPosition(0, compactStringToDirections("SDWASSD"), new Position(5, 2)),
			new SolutionFromPosition(1, compactStringToDirections("WDWDDSSAWDWWDDSASDSAWDDS"), new Position(0, 4)),
			new SolutionFromPosition(1, compactStringToDirections("DWWDDSASDSAWDDS"), new Position(2, 3, 3, 3)),
			new SolutionFromPosition(2, compactStringToDirections("WWDSDDWWDDSSSSAAA"), new Position(0, 4)),
			new SolutionFromPosition(2, compactStringToDirections("SDDWWDDSSSSAAA"), new Position(1, 1, 2, 1))
		};
		
		for(SolutionFromPosition solutionFromPosition : solutionFromPositions) {
			testBoardSolution(solutionFromPosition);
		}
	}
}
