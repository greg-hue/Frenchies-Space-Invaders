package screen;

import audio.AudioManager;
import engine.DrawManager;
import engine.InputManager;

/** Provides the shared hover, sound, and click behavior for page back actions. */
final class BackButton {
	private boolean selected;
	private boolean wasMousePressed = true;

	boolean update(final Screen screen) {
		InputManager inputManager = screen.inputManager;
		DrawManager drawManager = screen.drawManager;
		boolean hovered = drawManager.isBackButtonAt(screen,
				inputManager.getMouseX(), inputManager.getMouseY());
		if (hovered && !this.selected)
			AudioManager.playSFX("audio/sfx/menu_move.wav");
		this.selected = hovered;

		boolean mousePressed = inputManager.isMousePressed();
		boolean newMouseClick = mousePressed && !this.wasMousePressed;
		this.wasMousePressed = mousePressed;
		return newMouseClick && screen.inputDelay.checkFinished() && hovered;
	}

	void draw(final Screen screen) {
		screen.drawManager.drawBackButton(screen, this.selected);
	}
}
