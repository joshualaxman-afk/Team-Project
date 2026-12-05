package TeamProject;

import java.awt.Color;
import java.awt.Font;

import edu.princeton.cs.algs4.StdDraw;

/**
 * A simple clickable rectangular button for StdDraw screens.
 * (x, y) is the CENTER of the button in the current StdDraw scale.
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

	/** Draws the button; it lights up when hovered. Does not call show(). */
	public void draw(boolean hovered) {
		StdDraw.setPenColor(hovered ? Color.ORANGE : new Color(90, 90, 90));
		StdDraw.filledRectangle(x, y, halfWidth, halfHeight);

		StdDraw.setPenColor(Color.LIGHT_GRAY);
		StdDraw.setPenRadius(0.004);
		StdDraw.rectangle(x, y, halfWidth, halfHeight);

		StdDraw.setPenColor(hovered ? Color.BLACK : Color.WHITE);
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, 20));
		StdDraw.text(x, y, label);
	}
}