
package screen;

import java.awt.event.KeyEvent;

import audio.AudioManager;
import engine.Cooldown;
import engine.Core;
import entity.Ship;

/** Lets the player customize the ship's color. */
public class HangarScreen extends Screen {

    private static final int SELECTION_TIME = 200;

    private final Cooldown selectionCooldown;
    private final BackButton backButton = new BackButton();
    private final Ship previewShip;
    private boolean wasMousePressed;

    public HangarScreen(final int width, final int height, final int fps) {
        super(width, height, fps);

        this.returnCode = 1;
        this.selectionCooldown = Core.getCooldown(SELECTION_TIME);
        this.selectionCooldown.reset();
        this.previewShip = new Ship(width / 2 - 13, height / 2 - 8);
    }

    @Override
    public final int run() {
        super.run();
        return this.returnCode;
    }

    @Override
    protected void update() {
        super.update();
        boolean backClicked = this.backButton.update(this);

        boolean mouseDown = inputManager.isMousePressed();
        boolean mouseClick = mouseDown && !wasMousePressed;
        wasMousePressed = mouseDown;

        if (this.inputDelay.checkFinished() && mouseClick) {
            int mouseX = inputManager.getMouseX();
            int mouseY = inputManager.getMouseY();

            if (backClicked
                    || this.drawManager.isBackButtonAt(this, mouseX, mouseY)
                    || mouseY >= this.height - 42) {
                returnToMenu();
            } else if (mouseX < this.width / 2) {
                changeColor(-1);
            } else if (mouseX > this.width / 2) {
                changeColor(1);
            }
        } else if (this.inputDelay.checkFinished()
                && this.selectionCooldown.checkFinished()) {
            if (this.inputManager.isKeyDown(KeyEvent.VK_LEFT)
                    || this.inputManager.isKeyDown(KeyEvent.VK_A)) {
                changeColor(-1);
            } else if (this.inputManager.isKeyDown(KeyEvent.VK_RIGHT)
                    || this.inputManager.isKeyDown(KeyEvent.VK_D)) {
                changeColor(1);
            } else if (this.inputManager.isKeyDown(KeyEvent.VK_ESCAPE)) {
                returnToMenu();
            }
        }

        draw();
    }

    private void draw() {
        this.drawManager.initDrawing(this);

        this.drawManager.drawCenteredBigString(this, "Hangar",
                this.getHeight() / 5);

        this.previewShip.setColor(ShipCustomization.getColor());
        this.drawManager.drawEntity(this.previewShip,
                this.previewShip.getPositionX(),
                this.previewShip.getPositionY());

        this.drawManager.drawCenteredRegularString(this,
                "Color: " + ShipCustomization.getColorName(),
                this.getHeight() / 2 + 45);
        this.drawManager.drawCenteredRegularString(this,
                "Left/Right or click a side: change color",
                this.getHeight() - 90);
        this.drawManager.drawCenteredRegularString(this,
                "Esc or click Back: return to menu",
                this.getHeight() - 24);

        this.backButton.draw(this);
        this.drawManager.completeDrawing(this);
    }

    private void changeColor(final int direction) {
        ShipCustomization.changeColor(direction);
        this.selectionCooldown.reset();
        AudioManager.playSFX("audio/sfx/menu_move.wav");
    }

    private void returnToMenu() {
        this.returnCode = 1;
        this.isRunning = false;
        AudioManager.playSFX("audio/sfx/menu_back.wav");
    }
}
