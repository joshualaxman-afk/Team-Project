package TeamProject;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;

import edu.princeton.cs.algs4.StdDraw;

/**
 * A simple clickable rectangular button for StdDraw screens.
 * (x, y) is the CENTER of the button in the current StdDraw scale.
 * @author joshualaxman
 */
public class Button {
	private final double x, y, halfWidth, halfHeight;
	private final String label;

	/**
	 * Construct the data needed to keep enough state to be able to draw and interact with a button on the screen.
	 * 
	 * @param x
	 * @param y
	 * @param width
	 * @param height
	 * @param label
	 */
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
	private static Font buttonFont = new Font("SansSerif", Font.BOLD, 20);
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
		StdDraw.setFont(buttonFont);
		StdDraw.text(x, y, label);
	}
	
	/**
	 * In order to not need to guess on how big a button needs to be when rendering text, we measure it out first.
	 * @param text
	 * @return The size of the button as a {@code DoublePoint}.
	 */
	public static DoublePoint buttonSize(String text) {
		FontMetrics fontMetrics = UI.getUiJFrame().getFontMetrics(buttonFont);
		return new DoublePoint(
			fontMetrics.stringWidth(text), Math.abs(fontMetrics.getMaxAscent() - fontMetrics.getMaxDescent())
		).divide(
			new DoublePoint(UI.canvasWidth(), UI.canvasHeight())
		).multiply(
			new DoublePoint(UI.viewHalfWidth() * 2, UI.viewHalfHeight() * 2)
		).add(
			new DoublePoint(0.2 * 2, 0.1 * 2)
		);
	}
	
	/**
	 * This is information about the name of the button and what to do when the user clicks on the button, that is, 
	 * a {@code handler}.
	 */
	public static record ButtonInfo(String name, Runnable handler) {}
	
	/**
	 * Draw many buttons at once starting from the top-left corner. Be warned, however, that it will not wrap over to 
	 * make sure that all the buttons are on the screen.
	 * 
	 * @param mouseX
	 * @param mouseY
	 * @param clicked
	 * @param buttonInfos
	 */
	public static void drawButtons(double mouseX, double mouseY, boolean clicked, ButtonInfo ...buttonInfos) {
		if(!UI.isEnabled()) {
			return;
		}
		
		double left = UI.centerX() - UI.viewHalfWidth();
		double top = UI.centerY() + UI.viewHalfHeight();
		DoublePoint currentPosition = new DoublePoint(left + 0.15, top - 0.4);
		for(ButtonInfo buttonInfo : buttonInfos) {
			DoublePoint buttonSize = Button.buttonSize(buttonInfo.name());
			currentPosition.x += buttonSize.x / 2;
			
			Button button = new Button(
				currentPosition.x, currentPosition.y, buttonSize.x, buttonSize.y, buttonInfo.name()
			);
			
			currentPosition.x += (buttonSize.x / 2) + 0.1;
			
			boolean doesButtonContainMouse = button.contains(mouseX, mouseY);
			button.draw(doesButtonContainMouse);
			if(doesButtonContainMouse && clicked) {
				buttonInfo.handler.run();
			}
		}
	}
}