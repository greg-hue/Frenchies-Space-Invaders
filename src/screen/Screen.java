package screen;

import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import audio.AudioControls;
import engine.ControlsConfig;
import engine.Cooldown;
import engine.Core;
import engine.DrawManager;
import engine.GameColors;
import engine.InputManager;

import java.awt.Graphics;
import engine.Starfield;

/**
 * Implements a generic screen.
 *
 * @author <a href="mailto:RobertoIA1987@gmail.com">Roberto Izquierdo Amo</a>
 *
 */
public class Screen {

	private static final int INPUT_DELAY = 1000;

	protected DrawManager drawManager;
	protected InputManager inputManager;
	protected Logger logger;

	protected int width;
	protected int height;

	private final Starfield starfield;

	protected int fps;
	protected Insets insets;
	protected Cooldown inputDelay;

	protected boolean isRunning;
	protected int returnCode;

	private static boolean muteKeyWasDown;

	public Screen(final int width, final int height, final int fps) {
		this.width = width;
		this.height = height;
		this.starfield = new Starfield(width, height);
		this.fps = fps;

		this.drawManager = Core.getDrawManager();
		this.inputManager = Core.getInputManager();
		this.logger = Core.getLogger();
		this.inputDelay = Core.getCooldown(INPUT_DELAY);
		this.inputDelay.reset();
		this.returnCode = 0;
	}

	public void initialize() {
	}

	public int run() {
		this.isRunning = true;
		long previousTime = System.nanoTime();

		while (this.isRunning) {
			long time = System.currentTimeMillis();

			long currentTime = System.nanoTime();
			double deltaSeconds =
					(currentTime - previousTime) / 1_000_000_000.0;
			previousTime = currentTime;

			this.starfield.update(deltaSeconds);
			update();

			time = (1000 / this.fps) - (System.currentTimeMillis() - time);
			if (time > 0) {
				try {
					TimeUnit.MILLISECONDS.sleep(time);
				} catch (InterruptedException e) {
					return 0;
				}
			}
		}

		return 0;
	}

	protected void update() {
		handleMuteKey();
	}

	private void handleMuteKey() {
		boolean muteKeyDown = inputManager.isKeyDown(KeyEvent.VK_M);
		if (muteKeyDown && !muteKeyWasDown && usesGlobalMuteKey()
				&& !isMuteKeyBoundElsewhere())
			AudioControls.toggleMute();
		muteKeyWasDown = muteKeyDown;
	}

	private static boolean isMuteKeyBoundElsewhere() {
		return ControlsConfig.getKey(ControlsConfig.LEFT) == KeyEvent.VK_M
				|| ControlsConfig.getKey(ControlsConfig.RIGHT) == KeyEvent.VK_M
				|| ControlsConfig.getKey(ControlsConfig.FIRE) == KeyEvent.VK_M;
	}

	protected boolean usesGlobalMuteKey() {
		return true;
	}

	public final int getWidth() {
		return this.width;
	}

	public final int getHeight() {
		return this.height;
	}

	public final void drawBackground(final Graphics graphics) {
		this.starfield.draw(graphics);
	}

	/**
	 * Méthode unifiée pour dessiner une option de menu avec les chevrons et les couleurs.
	 */
	protected final void drawMenuOption(final Graphics graphics, final String text, final int x, final int y, final boolean isSelected) {
		if (isSelected) {
			graphics.setColor(GameColors.HIGHLIGHT);
			graphics.drawString("> " + text.toUpperCase() + " <", x, y);
		} else {
			graphics.setColor(GameColors.TEXT);
			graphics.drawString("  " + text.toUpperCase() + "  ", x, y);
		}
	}
}
