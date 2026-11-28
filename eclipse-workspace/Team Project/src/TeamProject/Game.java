package TeamProject;

import java.util.ArrayList;

import edu.princeton.cs.algs4.StdDraw;
import edu.princeton.cs.algs4.StdOut;

public class Game {
	private static boolean gameOver = false;
	private static Block block;
	private static Board board;

	public static void main(String[] args) {
		startGame();
	}

	private static void startGame() {
		String[] level = { "###      ", "###      ", "#######  ", " ########", "    ##G  " };

		board = new Board(level, '#', 'G');
		block = new Block(new Position(1, 1), board);

		UI.init(board);
		UI.drawBoard(block, board);
		UI.drawGraph(board);
ArrayList<Direction> solution = board.solveBoard(block.getStartingPosition());
//Direction[] solution = { 
//Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT, Direction.UP};
StdOut.println(solution);
for(Direction direction : solution) {
//block.move(direction);
//StdDraw.pause(300);
}
		while (!gameOver) {
			if (StdDraw.hasNextKeyTyped()) {
				switch (StdDraw.nextKeyTyped()) {
				case 'w' -> block.moveUp();
				case 's' -> block.moveDown();
				case 'a' -> block.moveLeft();
				case 'd' -> block.moveRight();
				}
			}
			StdDraw.pause(20);
		}
	}

	public static void lostGame() {
		gameOver = true;
		System.out.print("Lost Game");
		UI.drawLoseScreen();
	}

	public static void wonGame() {
		gameOver = true;
		System.out.print("Win Game");
		UI.drawWinScreen();
	}
}
