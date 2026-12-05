
package screen;

import audio.AudioManager;
import engine.Core;
import java.awt.Canvas;
import java.awt.event.MouseEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameModeMouseTest {
    private final Canvas source = new Canvas();
    private boolean originalMuted;

    @BeforeEach
    void setUp() {
        originalMuted = AudioManager.isMuted();
        AudioManager.setMuted(true);
        releaseMouse(0, 0);
    }

    @AfterEach
    void cleanUp() {
        releaseMouse(0, 0);
        Core.getInputManager().mouseExited(
                mouseEvent(MouseEvent.MOUSE_EXITED, 0, 0, MouseEvent.NOBUTTON));
        AudioManager.setMuted(originalMuted);
    }

    @Test
    void clickingPlayOpensTheGameModeMenu() {
        TitleScreen screen = new TitleScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        screen.update();
        int[] point = pointForTitleOption(screen, 2);

        pressMouse(point[0], point[1]);
        screen.update();

        assertEquals(2, screen.returnCode);
        assertFalse(screen.isRunning);
    }

    @Test
    void hoveringSelectsAndClickingEachModeReturnsItsModeCode() {
        GameModeScreen hovered = new GameModeScreen(448, 520, 60);
        hovered.inputDelay = Core.getCooldown(0);
        hovered.isRunning = true;
        hovered.update();

        int[] hoverPoint = pointForOption(hovered, 1);
        Core.getInputManager().mouseMoved(
                mouseEvent(MouseEvent.MOUSE_MOVED,
                        hoverPoint[0], hoverPoint[1], MouseEvent.NOBUTTON));
        hovered.update();

        assertEquals(1, hovered.getSelectedGameMode());
        assertTrue(hovered.isRunning);

        clickOption(0, 8);
        clickOption(1, 2);
        clickOption(2, 1);
    }

    @Test
    void clickingEachGameModeOptionReturnsItsModeCode() {
        clickOption(0, 8);
        clickOption(1, 2);
        clickOption(2, 1);
    }

    private void clickOption(int option, int expectedCode) {
        GameModeScreen screen = new GameModeScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        screen.update();

        int[] point = pointForOption(screen, option);
        pressMouse(point[0], point[1]);
        screen.update();

        assertEquals(expectedCode, screen.returnCode);
        assertFalse(screen.isRunning);

        releaseMouse(point[0], point[1]);
        screen.update();
    }

    private int[] pointForTitleOption(TitleScreen screen, int option) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().getMenuOptionAt(screen, x, y) == option) {
                    return new int[] { x, y };
                }
            }
        }
        fail("No clickable point found for title option " + option);
        return new int[] { 0, 0 };
    }

    private int[] pointForOption(GameModeScreen screen, int option) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().getGameModeOptionAt(screen, x, y) == option) {
                    return new int[] { x, y };
                }
            }
        }
        fail("No clickable point found for game mode option " + option);
        return new int[] { 0, 0 };
    }

    private void pressMouse(int x, int y) {
        Core.getInputManager().mousePressed(
                mouseEvent(MouseEvent.MOUSE_PRESSED, x, y, MouseEvent.BUTTON1));
    }

    private void releaseMouse(int x, int y) {
        Core.getInputManager().mouseReleased(
                mouseEvent(MouseEvent.MOUSE_RELEASED, x, y, MouseEvent.BUTTON1));
    }

    private MouseEvent mouseEvent(int id, int x, int y, int button) {
        return new MouseEvent(source, id, System.currentTimeMillis(), 0,
                x, y, 1, false, button);
    }
}
