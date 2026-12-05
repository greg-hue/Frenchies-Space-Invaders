package screen;

import java.awt.event.KeyEvent;

import audio.AudioManager;
import records.RecordsService;

/** Local browsing page for completed runs and achievements. */
public final class PlayerRecordsScreen extends Screen {
    private final RecordsService service;
    private int tab;
    private long nextInputAt;
    private final BackButton backButton = new BackButton();

    public PlayerRecordsScreen(final int width, final int height,
            final int fps, final RecordsService service) {
        super(width, height, fps);
        this.service = service;
        this.returnCode = 1;
    }

    @Override
    public int run() {
        super.run();
        return this.returnCode;
    }

    protected void update() {
        super.update();
        boolean backClicked = this.backButton.update(this);
        this.drawManager.initDrawing(this);
        this.drawManager.drawRecordsPage(this, this.service, this.tab);
        this.backButton.draw(this);
        this.drawManager.completeDrawing(this);
        if (!this.inputDelay.checkFinished()
                || System.currentTimeMillis() < this.nextInputAt)
            return;
        if (backClicked) {
            returnToMenu();
            return;
        }
        if (this.inputManager.isKeyDown(KeyEvent.VK_ESCAPE)
                || this.inputManager.isKeyDown(KeyEvent.VK_SPACE)) {
            returnToMenu();
        } else if (this.inputManager.isKeyDown(KeyEvent.VK_LEFT)
                || this.inputManager.isKeyDown(KeyEvent.VK_RIGHT)) {
            this.tab = 1 - this.tab;
            this.nextInputAt = System.currentTimeMillis() + 250;
            AudioManager.playSFX("audio/sfx/menu_move.wav");
        }
    }

    private void returnToMenu() {
        AudioManager.playSFX("audio/sfx/menu_back.wav");
        this.returnCode = 1;
        this.isRunning = false;
    }
}
