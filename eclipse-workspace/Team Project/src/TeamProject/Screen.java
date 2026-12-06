package TeamProject;

/**
 * One full window screen of the game Game calls update() every frame. Menu
 * screens get key presses through keyTyped(); gameplay keys are handled
 * directly in Game.
 * 
 * @author joshualaxman
 */
public interface Screen {
	/** Called once each time this screen becomes the active one. */
	default void onEnter() {
	}

	/**
	 * Called after the window size changes (fullscreen toggled) while this screen
	 * is active.
	 */
	default void onWindowChanged() {
	}

	/**
	 * Draws one frame and reacts to the mouse.
	 * 
	 * @param mx      mouse x pos
	 * @param my      mouse y pos
	 * @param clicked true only on the frame the mouse button went down
	 */
	void update(double mx, double my, boolean clicked);

	/**
	 * Called for key presses on menu screens. Not used by the play screen (Game
	 * handles those).
	 */
	default void keyTyped(char key) {
	}
}