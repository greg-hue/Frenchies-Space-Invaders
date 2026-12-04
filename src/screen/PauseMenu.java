package screen;

import java.awt.event.KeyEvent;

import audio.AudioManager;
import engine.Core;
import engine.Cooldown;
import engine.DrawManager;
import engine.InputManager;

/** Handles the shared pause menu used by both gameplay modes. */
final class PauseMenu {
	static final int NO_ACTION = 0;
	static final int CONTINUE = 1;
	static final int QUIT = 2;

	private static final int SELECTION_INTERVAL = 200;

	private final Cooldown selectionCooldown = Core.getCooldown(SELECTION_INTERVAL);
	private int selectedOption;
	private boolean escapeWasDown;
	private boolean confirmWasDown;
	private boolean mouseWasPressed;

	void open(final InputManager inputManager) {
		this.selectedOption = 0;
		this.escapeWasDown = inputManager.isKeyDown(KeyEvent.VK_ESCAPE);
		this.confirmWasDown = isConfirmKeyDown(inputManager);
		this.mouseWasPressed = inputManager.isMousePressed();
		this.selectionCooldown.reset();
	}

	int update(final Screen screen, final InputManager inputManager,
			final DrawManager drawManager) {
		boolean escapeDown = inputManager.isKeyDown(KeyEvent.VK_ESCAPE);
		boolean confirmDown = isConfirmKeyDown(inputManager);
		boolean mousePressed = inputManager.isMousePressed();
		int hoveredOption = drawManager.getPauseMenuOptionAt(screen,
				inputManager.getMouseX(), inputManager.getMouseY());

		if (hoveredOption != -1 && hoveredOption != this.selectedOption) {
			this.selectedOption = hoveredOption;
			AudioManager.playSFX("audio/sfx/menu_move.wav");
		}

		if (this.selectionCooldown.checkFinished()) {
			if (inputManager.isKeyDown(KeyEvent.VK_UP)
					|| inputManager.isKeyDown(KeyEvent.VK_W)) {
				this.selectedOption = 1 - this.selectedOption;
				this.selectionCooldown.reset();
				AudioManager.playSFX("audio/sfx/menu_move.wav");
			} else if (inputManager.isKeyDown(KeyEvent.VK_DOWN)
					|| inputManager.isKeyDown(KeyEvent.VK_S)) {
				this.selectedOption = 1 - this.selectedOption;
				this.selectionCooldown.reset();
				AudioManager.playSFX("audio/sfx/menu_move.wav");
			}
		}

		int action = NO_ACTION;
		if (escapeDown && !this.escapeWasDown) {
			action = CONTINUE;
		} else if ((confirmDown && !this.confirmWasDown)
				|| (mousePressed && !this.mouseWasPressed
						&& hoveredOption != -1)) {
			this.selectedOption = hoveredOption == -1
					? this.selectedOption : hoveredOption;
			action = this.selectedOption == 0 ? CONTINUE : QUIT;
		}

		this.escapeWasDown = escapeDown;
		this.confirmWasDown = confirmDown;
		this.mouseWasPressed = mousePressed;
		if (action != NO_ACTION)
			AudioManager.playSFX(action == CONTINUE
					? "audio/sfx/menu_select.wav" : "audio/sfx/menu_back.wav");
		return action;
	}

	void draw(final Screen screen, final DrawManager drawManager) {
		drawManager.drawPauseMenu(screen, this.selectedOption);
	}

	private static boolean isConfirmKeyDown(final InputManager inputManager) {
		return inputManager.isKeyDown(KeyEvent.VK_ENTER)
				|| inputManager.isKeyDown(KeyEvent.VK_SPACE);
	}
}
