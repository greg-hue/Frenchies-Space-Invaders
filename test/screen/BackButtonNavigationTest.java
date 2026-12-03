package screen;

import audio.AudioManager;
import engine.Core;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import records.RecordsService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BackButtonNavigationTest {
    @TempDir
    Path temp;

    private final Canvas source = new Canvas();
    private boolean previousMute;

    @BeforeEach
    void setUp() {
        previousMute = AudioManager.isMuted();
        AudioManager.setMuted(true);
        releaseInput();
    }

    @AfterEach
    void cleanUp() {
        releaseInput();
        AudioManager.setMuted(previousMute);
    }

    @Test
    void audioAndGameplayBackButtonsReturnToSettings() {
        AudioControlScreen audio = new AudioControlScreen(448, 520, 60);
        clickBack(audio);
        assertFalse(audio.isRunning);
        assertEquals(4, audio.returnCode);

        GameplaySettingsScreen gameplay =
                new GameplaySettingsScreen(448, 520, 60);
        clickBack(gameplay);
        assertFalse(gameplay.isRunning);
        assertEquals(4, gameplay.returnCode);
    }

    @Test
    void recordsBackButtonReturnsToMainMenu() {
        RecordsService service = new RecordsService(temp.resolve("profile.properties"));
        try {
            PlayerRecordsScreen records =
                    new PlayerRecordsScreen(448, 520, 60, service);
            clickBack(records);
            assertFalse(records.isRunning);
            assertEquals(1, records.returnCode);
        } finally {
            service.close();
        }
    }

    @Test
    void highScoresReturnWithEscapeOrBackButtonButNotSpace() {
        HighScoreScreen keyboard = new HighScoreScreen(448, 520, 60);
        keyboard.inputDelay = Core.getCooldown(0);
        keyboard.isRunning = true;
        keyboard.update();
        key(KeyEvent.VK_SPACE, true);
        keyboard.update();
        assertTrue(keyboard.isRunning, "Space should not leave High Scores");
        key(KeyEvent.VK_SPACE, false);
        key(KeyEvent.VK_ESCAPE, true);
        keyboard.update();
        assertFalse(keyboard.isRunning, "Escape should return to the menu");
        key(KeyEvent.VK_ESCAPE, false);

        HighScoreScreen mouse = new HighScoreScreen(448, 520, 60);
        clickBack(mouse);
        assertFalse(mouse.isRunning);
    }

    private void clickBack(final Screen screen) {
        screen.inputDelay = Core.getCooldown(0);
        screen.isRunning = true;
        screen.update();
        int[] point = pointForBackButton(screen);
        Core.getInputManager().mouseMoved(mouseEvent(
                MouseEvent.MOUSE_MOVED, point[0], point[1]));
        Core.getInputManager().mousePressed(mouseEvent(
                MouseEvent.MOUSE_PRESSED, point[0], point[1]));
        screen.update();
        Core.getInputManager().mouseReleased(mouseEvent(
                MouseEvent.MOUSE_RELEASED, point[0], point[1]));
    }

    private int[] pointForBackButton(final Screen screen) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().isBackButtonAt(screen, x, y))
                    return new int[] { x, y };
            }
        }
        throw new AssertionError("No clickable point found for Back");
    }

    private void key(final int code, final boolean down) {
        KeyEvent event = new KeyEvent(source,
                down ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
                System.currentTimeMillis(), 0, code, KeyEvent.CHAR_UNDEFINED);
        if (down)
            Core.getInputManager().keyPressed(event);
        else
            Core.getInputManager().keyReleased(event);
    }

    private MouseEvent mouseEvent(final int id, final int x, final int y) {
        return new MouseEvent(source, id, System.currentTimeMillis(), 0,
                x, y, 1, false, MouseEvent.BUTTON1);
    }

    private void releaseInput() {
        for (int code = 0; code < 256; code++)
            key(code, false);
        Core.getInputManager().mouseReleased(mouseEvent(
                MouseEvent.MOUSE_RELEASED, 0, 0));
        Core.getInputManager().mouseExited(mouseEvent(
                MouseEvent.MOUSE_EXITED, 0, 0));
    }
}
