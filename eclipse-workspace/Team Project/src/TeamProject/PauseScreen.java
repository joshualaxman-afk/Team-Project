package TeamProject;

import java.awt.Color;
import java.awt.Font;

import edu.princeton.cs.algs4.StdDraw;

/** 
 * Pause menu drawn over a frozen, slightly dimmed copy of the game. 
 * @author joshualaxman
 */

public class PauseScreen implements Screen {

	private static Button[] buttons() {
		String[] labels = {
			"Resume",
			"Restart Level",
			
			UI.isFullscreen() ? "Windowed" : "Fullscreen",
			"Graph: " + (UI.isGraphEnabled() ? "On" : "Off"),
			"Show Solution",
			"Back to Title",
			"Quit"
		};
		Button[] buttons = new Button[labels.length];
		for (int i = 0; i < labels.length; i++) {
			buttons[i] = new Button(UI.centerX(), UI.centerY() + 1.6 - i * 0.8, 3.4, 0.6, labels[i]);
		}
		return buttons;
	}

	@Override
	public void update(double mx, double my, boolean clicked) {
		if (!UI.isEnabled()) return;

		// The game is paused, so this draws the same frame every time (no blur).
		UI.drawGameLayers(Game.getBlock(), Game.getBoard());
		UI.drawDim();

		StdDraw.setPenColor(Color.WHITE);
		StdDraw.setFont(new Font("SansSerif", Font.BOLD, 30));
		StdDraw.text(UI.centerX(), UI.centerY() + 2.6, "Paused");

		Button[] buttons = buttons();
		for (Button b : buttons) {
			b.draw(b.contains(mx, my));
		}
		UI.show();

		if (clicked) {
			handleClick(Button.hit(buttons, mx, my));
		}
	}
	/**
	 * This is a helper method that handles the button clicks
	 * of the pause screen.
	 * @param index is the button that was clicked
	 */
	private void handleClick(int index) {
		switch (index) {
		case 0: Game.setScreen(Game.PLAY); break;      // Resume
		case 1: Game.reset(); break;                    // Restart (reset returns to PLAY)
		case 2: UI.toggleFullscreen(); break;
		case 3: UI.toggleIsGraphEnabled(); break;
		case 4: Game.setScreen(Game.PLAY); Game.showSolution(); break;
		
		case 5: Game.startGame(); break; // Back to title screen
		case 6: System.exit(0); break;                 // Quit
		default: break;
		}
	}

	@Override
	public void keyTyped(char key) {
		if (key == 27 || key == 'm') {
			Game.setScreen(Game.PLAY);
		}
	}
}