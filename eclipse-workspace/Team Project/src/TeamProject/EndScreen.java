package TeamProject;

import java.awt.Color;
import java.awt.Font;

import edu.princeton.cs.algs4.StdDraw;

/**
 * The win and lose screens. Not a Screen itself: PlayScreen draws it while the
 * game is over.
 * @author joshualaxman
 */

public class EndScreen {

	public static void draw(boolean won, double mx, double my) {
		if (won) {
			draw(new Color(34, 139, 34), Color.WHITE, "You Won!", mx, my);
		} else {
			draw(new Color(178, 34, 34), Color.WHITE, "You Lost!", mx, my);
		}
	}

	private static void draw(Color background, Color textColor, String message, double mx, double my) {
		if (!UI.isEnabled())
			return;

		StdDraw.clear(background);

		// Font size is based on the board (not the window), so it doesn't grow in
		// fullscreen.
		int fontSize = Math.max(14, Math.min(48, UI.boardPixelWidth() / 6));
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, fontSize));
		StdDraw.setPenColor(textColor);
		StdDraw.text(UI.centerX(), UI.centerY(), message);

		PlayScreen.drawMenuButton(mx, my);
		StdDraw.show();
	}
}