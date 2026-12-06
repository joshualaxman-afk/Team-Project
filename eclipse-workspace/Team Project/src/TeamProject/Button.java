package TeamProject;

import java.awt.Color;
import java.awt.Font;

import edu.princeton.cs.algs4.StdDraw;

/**
 * A simple clickable rectangular button for StdDraw screens.
 * (x, y) is the CENTER of the button in the current StdDraw scale.
 * @author joshualaxman
 */
public class Button {
	private final double x, y, halfWidth, halfHeight;
	private final String label;

	public Button(double x, double y, double width, double height, String label) {
		this.x = x;
		this.y = y;
		this.halfWidth = width / 2;
		this.halfHeight = height / 2;
		this.label = label;
	}

	/** True if the given point (in StdDraw coordinates) is inside the button. */
	public boolean contains(double px, double py) {
		return Math.abs(px - x) <= halfWidth && Math.abs(py - y) <= halfHeight;
	}

	/** Index of the first button containing (px, py), or -1 if none. */
	public static int hit(Button[] buttons, double px, double py) {
		for (int i = 0; i < buttons.length; i++) {
			if (buttons[i].contains(px, py)) return i;
		}
		return -1;
	}

	/** Draws the button; it lights up when hovered. Does not call show(). */
	public void draw(boolean hovered) {
		draw(hovered, false);
	}

	/** Same as draw(hovered), but a highlighted button (e.g. the current level) gets a darker orange fill. */
	public void draw(boolean hovered, boolean highlighted) {
		Color fill = hovered ? Color.ORANGE
				: highlighted ? new Color(170, 100, 0)
				: new Color(90, 90, 90);
		StdDraw.setPenColor(fill);
		StdDraw.filledRectangle(x, y, halfWidth, halfHeight);

		StdDraw.setPenColor(Color.LIGHT_GRAY);
		StdDraw.setPenRadius(0.004);
		StdDraw.rectangle(x, y, halfWidth, halfHeight);
		StdDraw.setPenRadius(); // restore default so later drawing isn't affected

		StdDraw.setPenColor(hovered ? Color.BLACK : Color.WHITE);
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, 20));
		StdDraw.text(x, y, label);
	}
}