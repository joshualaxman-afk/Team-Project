package TeamProject;

import java.awt.Color;
import java.awt.Font;

import edu.princeton.cs.algs4.StdDraw;

/**
 * Title screen shown before the game starts. Call show() once; it blocks
 * until the player chooses Play (or exits the program if they choose Quit).
 * @author joshualaxman
 */
public class TitleScreen {
	private static final int WIDTH = 600;
	private static final int HEIGHT = 450;

	/** Shows the title screen and returns when the player presses Play. */
	public static void show() {
		StdDraw.setCanvasSize(WIDTH, HEIGHT);
		StdDraw.setXscale(0, WIDTH);
		StdDraw.setYscale(0, HEIGHT);
		StdDraw.enableDoubleBuffering();

		Button play = new Button(WIDTH / 2.0, 190, 200, 50, "PLAY");
		Button help = new Button(WIDTH / 2.0, 125, 200, 50, "HOW TO PLAY");
		Button quit = new Button(WIDTH / 2.0, 60, 200, 50, "QUIT");
		Button back = new Button(WIDTH / 2.0, 45, 160, 45, "BACK");

		boolean showHelp = false;
		boolean wasPressed = true; // ignore a click that is already held down

		while (true) {
			double mx = StdDraw.mouseX();
			double my = StdDraw.mouseY();
			boolean pressed = StdDraw.isMousePressed();
			boolean clicked = pressed && !wasPressed; // true only on the frame the click starts
			wasPressed = pressed;

			// Hit ENTER or SPACE to start
			if (StdDraw.hasNextKeyTyped()) {
				char key = StdDraw.nextKeyTyped();
				if (!showHelp && (key == '\n' || key == ' ')) break;
				if (showHelp && key == 27) showHelp = false; // Esc
			}

			// Draw
			StdDraw.clear(Color.DARK_GRAY);
			if (showHelp) {
				drawHelp();
				back.draw(back.contains(mx, my));
				if (clicked && back.contains(mx, my)) showHelp = false;
			} else {
				drawTitle();
				play.draw(play.contains(mx, my));
				help.draw(help.contains(mx, my));
				quit.draw(quit.contains(mx, my));

				if (clicked) {
					if (play.contains(mx, my)) break;
					if (help.contains(mx, my)) showHelp = true;
					if (quit.contains(mx, my)) System.exit(0);
				}
			}
			StdDraw.show();
			StdDraw.pause(20);
		}

		// Wait for the mouse to be released so the Play click doesn't leak into the game
		while (StdDraw.isMousePressed()) {
			StdDraw.pause(10);
		}
		while (StdDraw.hasNextKeyTyped()) {
			StdDraw.nextKeyTyped(); // clear leftover key presses
		}
		StdDraw.setPenRadius(); // restore default pen so UI draws normally
	}

	private static void drawTitle() {
		// Decorative block made of two orange cells sitting on floor tiles
		StdDraw.setPenColor(Color.LIGHT_GRAY);
		for (int i = 0; i < 5; i++) {
			StdDraw.filledSquare(WIDTH / 2.0 - 120 + i * 60, 345, 28);
		}
		StdDraw.setPenColor(Color.ORANGE);
		StdDraw.filledSquare(WIDTH / 2.0 - 60, 345, 26);
		StdDraw.filledSquare(WIDTH / 2.0, 345, 26);

		StdDraw.setPenColor(Color.WHITE);
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, 54));
		StdDraw.text(WIDTH / 2.0, 270, "BLOXORZ");

		StdDraw.setPenColor(Color.LIGHT_GRAY);
		StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 14));
		StdDraw.text(WIDTH / 2.0, 235, "Roll the block onto the red goal tile");
	}

	private static void drawHelp() {
		StdDraw.setPenColor(Color.ORANGE);
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, 32));
		StdDraw.text(WIDTH / 2.0, 400, "HOW TO PLAY");

		String[] lines = {
			"W / A / S / D  -  roll the block",
			"R  -  restart the level",
			"N / P  -  next / previous level",
			"G  -  toggle position graph",
			"L  -  auto-solve the level",
			"",
			"Don't fall off the edge!",
			"Stand the block upright on the red tile to win."
		};
		StdDraw.setPenColor(Color.WHITE);
		StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 18));
		for (int i = 0; i < lines.length; i++) {
			StdDraw.text(WIDTH / 2.0, 340 - i * 30, lines[i]);
		}
	}
}