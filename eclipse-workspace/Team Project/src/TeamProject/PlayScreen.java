package TeamProject;

/**
 * The normal gameplay screen: draws the board and the Menu button.
 * @author joshualaxman
 */
public class PlayScreen implements Screen {

	/** The small "Menu" button in the top-left corner of the window. */
	private static Button menuButton() {
		double w = 1.4, h = 0.6;
		double left = UI.centerX() - UI.viewHalfWidth();
		double top = UI.centerY() + UI.viewHalfHeight();
		return new Button(left + 0.15 + w / 2, top - 0.15 - h / 2, w, h, "Menu");
	}

	/** Draws the Menu button. Does not show(). Also used by EndScreen. */
	static void drawMenuButton(double mx, double my) {
		if (!UI.isEnabled())
			return;
		Button b = menuButton();
		b.draw(b.contains(mx, my));
	}

	@Override
	public void update(double mx, double my, boolean clicked) {
		if (Game.isGameOver()) {
			EndScreen.draw(Game.hasWon(), mx, my); // redrawn each frame so it survives a fullscreen toggle
		} else {
			UI.drawGameLayers(Game.getBlock(), Game.getBoard());
			drawMenuButton(mx, my);
			UI.show();
			Game.getBlock().advanceByMilliseconds(Game.GAME_ADVANCE_TIME_MILLISECONDS);
		}

		if (clicked && menuButton().contains(mx, my)) {
			Game.setScreen(Game.PAUSE);
		}
	}
}