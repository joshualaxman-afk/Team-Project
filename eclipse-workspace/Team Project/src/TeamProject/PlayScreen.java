package TeamProject;

/**
 * The normal gameplay screen: draws the board and the Menu button.
 * @author joshualaxman
 */
public class PlayScreen implements Screen {

	@Override
	public void update(double mx, double my, boolean clicked) {
		if (Game.isGameOver()) {
			EndScreen.draw(Game.hasWon(), mx, my, clicked); // redrawn each frame so it survives a fullscreen toggle
		} else {
			UI.drawGameLayers(Game.getBlock(), Game.getBoard());
			Button.drawButtons(
				mx, my, clicked,
				new Button.ButtonInfo("Menu", () -> { Game.setScreen(Game.PAUSE); }),
				new Button.ButtonInfo("Reset", () -> { Game.reset(); }),
				new Button.ButtonInfo("Next", () -> { Game.changeLevel(1); }),
				new Button.ButtonInfo("Previous", () -> { Game.changeLevel(-1); }),
				new Button.ButtonInfo("Solve", () -> { Game.solveLevel(); })
			);
			
			UI.show();
			Game.getBlock().advanceByMilliseconds(Game.GAME_ADVANCE_TIME_MILLISECONDS);
		}
	}
}