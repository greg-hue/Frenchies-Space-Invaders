
package screen;

import audio.AudioManager;
import engine.Core;
import engine.DrawManager;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HangarMouseTest {
    private final Canvas source = new Canvas();
    private boolean originalMuted;
    private int originalColorIndex;
    private Field colorIndex;

    @BeforeEach
    void setUp() throws Exception {
        originalMuted = AudioManager.isMuted();
        AudioManager.setMuted(true);
        colorIndex = ShipCustomization.class.getDeclaredField("selectedColorIndex");
        colorIndex.setAccessible(true);
        originalColorIndex = colorIndex.getInt(null);
        releaseMouse(0, 0);
    }

    @AfterEach
    void cleanUp() throws Exception {
        releaseMouse(0, 0);
        colorIndex.setInt(null, originalColorIndex);
        AudioManager.setMuted(originalMuted);
    }

    @Test
    void clickingHangarMenuOptionOpensColorSelection() {
        HangarMenuScreen screen = new HangarMenuScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        int[] point = pointForOption(screen, 1);
        pressMouse(screen, point[0], point[1]);

        assertEquals(HangarMenuScreen.OPEN_COLOR_SELECTION, screen.returnCode);
        assertFalse(screen.isRunning);
    }

    @Test
    void updatingHangarMenuRendersItsTitle() throws Exception {
        HangarMenuScreen screen = new HangarMenuScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        Core.getDrawManager().initDrawing(screen);
        Core.getDrawManager().completeDrawing(screen);

        screen.update();

        Field backBuffer = DrawManager.class.getDeclaredField("backBuffer");
        backBuffer.setAccessible(true);
        BufferedImage image = (BufferedImage) backBuffer.get(null);
        boolean hasGreenTitlePixel = false;

        for (int y = 0; y < screen.getHeight() / 3 && !hasGreenTitlePixel; y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                Color pixel = new Color(image.getRGB(x, y));
                if (pixel.getGreen() > pixel.getRed() * 2 + 20
                        && pixel.getGreen() > pixel.getBlue() * 2 + 20) {
                    hasGreenTitlePixel = true;
                    break;
                }
            }
        }

        assertTrue(hasGreenTitlePixel, "Hangar menu title should be rendered");
    }

    @Test
    void clickingEitherSideChangesColorAndBottomReturns() {
        HangarScreen screen = new HangarScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        String oldColor = ShipCustomization.getColorName();

        pressMouse(screen, 100, 250);
        assertNotEquals(oldColor, ShipCustomization.getColorName());

        pressMouse(screen, 100, 500);
        assertEquals(1, screen.returnCode);
        assertFalse(screen.isRunning);
    }

    @Test
    void clickingBackButtonReturnsFromColorSelection() {
        HangarScreen screen = new HangarScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        screen.isRunning = true;
        screen.update();

        int[] point = pointForBackButton(screen);
        pressMouse(screen, point[0], point[1]);

        assertEquals(1, screen.returnCode);
        assertFalse(screen.isRunning);
    }

    private int[] pointForOption(HangarMenuScreen screen, int option) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().getHangarMenuOptionAt(screen, x, y) == option) {
                    return new int[] { x, y };
                }
            }
        }
        fail("No clickable point found for hangar option " + option);
        return new int[] { 0, 0 };
    }

    private int[] pointForBackButton(Screen screen) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().isBackButtonAt(screen, x, y)) {
                    return new int[] { x, y };
                }
            }
        }
        fail("No clickable point found for Back");
        return new int[] { 0, 0 };
    }

    private void pressMouse(Screen screen, int x, int y) {
        Core.getInputManager().mousePressed(mouseEvent(
                MouseEvent.MOUSE_PRESSED, x, y, MouseEvent.BUTTON1));
        screen.update();
        releaseMouse(x, y);
        screen.update();
    }

    private void releaseMouse(int x, int y) {
        Core.getInputManager().mouseReleased(mouseEvent(
                MouseEvent.MOUSE_RELEASED, x, y, MouseEvent.BUTTON1));
    }

    private MouseEvent mouseEvent(int id, int x, int y, int button) {
        return new MouseEvent(source, id, System.currentTimeMillis(), 0,
                x, y, 1, false, button);
    }
}
