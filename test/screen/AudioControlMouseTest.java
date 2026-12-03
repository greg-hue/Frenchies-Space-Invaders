package screen;

import audio.AudioControls;
import audio.AudioManager;
import engine.Core;
import java.awt.Canvas;
import java.awt.event.MouseEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AudioControlMouseTest {
    private final Canvas source = new Canvas();
    private int previousBGMVolume;
    private int previousSFXVolume;
    private boolean previousMute;
    private AudioControlScreen screen;

    @BeforeEach
    void setUp() {
        previousBGMVolume = AudioManager.getBGMVolume();
        previousSFXVolume = AudioManager.getSFXVolume();
        previousMute = AudioManager.isMuted();
        AudioManager.setBGMVolume(50);
        AudioManager.setSFXVolume(50);
        AudioManager.setMuted(true);

        releaseMouse();
        screen = new AudioControlScreen(448, 520, 60);
        screen.inputDelay = Core.getCooldown(0);
        screen.isRunning = true;
        screen.update();
    }

    @AfterEach
    void cleanUp() {
        releaseMouse();
        AudioManager.setBGMVolume(previousBGMVolume);
        AudioManager.setSFXVolume(previousSFXVolume);
        AudioControls.saveBGMVolume();
        AudioControls.saveSFXVolume();
        AudioManager.setMuted(previousMute);
    }

    @Test
    void clickingEachVolumeBarSetsItsVolume() {
        clickAtVolume(AudioControlOption.BGM, 73);
        assertEquals(73, AudioManager.getBGMVolume());

        clickAtVolume(AudioControlOption.SFX, 27);
        assertEquals(27, AudioManager.getSFXVolume());
    }

    private void clickAtVolume(AudioControlOption option, int volume) {
        int[] point = pointForVolume(option.index, volume);
        assertEquals(option.index, Core.getDrawManager().getAudioSettingsOptionAt(
                screen, 3, point[0], point[1]));

        Core.getInputManager().mouseMoved(mouseEvent(
                MouseEvent.MOUSE_MOVED, point[0], point[1]));
        screen.update();
        Core.getInputManager().mousePressed(mouseEvent(
                MouseEvent.MOUSE_PRESSED, point[0], point[1]));
        screen.update();
        Core.getInputManager().mouseReleased(mouseEvent(
                MouseEvent.MOUSE_RELEASED, point[0], point[1]));
        screen.update();
    }

    private int[] pointForVolume(int option, int volume) {
        for (int y = 0; y < screen.getHeight(); y++) {
            for (int x = 0; x < screen.getWidth(); x++) {
                if (Core.getDrawManager().getAudioVolumeAt(screen, option, x, y) == volume)
                    return new int[] { x, y };
            }
        }
        throw new AssertionError("No clickable point found for volume " + volume);
    }

    private MouseEvent mouseEvent(int id, int x, int y) {
        return new MouseEvent(source, id, System.currentTimeMillis(), 0,
                x, y, 1, false, MouseEvent.BUTTON1);
    }

    private void releaseMouse() {
        Core.getInputManager().mouseReleased(mouseEvent(
                MouseEvent.MOUSE_RELEASED, 0, 0));
        Core.getInputManager().mouseExited(mouseEvent(
                MouseEvent.MOUSE_EXITED, 0, 0));
    }

    private enum AudioControlOption {
        BGM(0),
        SFX(1);

        private final int index;

        AudioControlOption(int index) {
            this.index = index;
        }
    }
}
