package audio;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AudioManagerBgmTest {
    @Test
    void requestingCurrentTrackAgainKeepsItsLoopingPlayback() throws Exception {
        Field initializedField = AudioManager.class.getDeclaredField("initialized");
        Field cacheField = AudioManager.class.getDeclaredField("audioCache");
        Field currentPathField = AudioManager.class.getDeclaredField("currentBgmPath");
        Field busField = AudioManager.class.getDeclaredField("bgmBus");
        Field playbackIdField = AudioBus.class.getDeclaredField("nextId");
        initializedField.setAccessible(true);
        cacheField.setAccessible(true);
        currentPathField.setAccessible(true);
        busField.setAccessible(true);
        playbackIdField.setAccessible(true);

        boolean wasInitialized = initializedField.getBoolean(null);
        AudioCache previousCache = (AudioCache) cacheField.get(null);
        String previousPath = (String) currentPathField.get(null);
        boolean wasMuted = AudioManager.isMuted();
        AudioBus bus = (AudioBus) busField.get(null);
        String path = "audio/bgm/music_menu.wav";

        try {
            initializedField.setBoolean(null, true);
            cacheField.set(null, new AudioCache());
            AudioManager.setMuted(true);
            AudioManager.stopBGM();

            int previousPlaybackId = playbackIdField.getInt(bus);
            AudioManager.playBGM(path);
            int firstPlaybackId = playbackIdField.getInt(bus);
            AudioManager.playBGM(path);

            assertEquals(previousPlaybackId + 1, firstPlaybackId);
            assertEquals(firstPlaybackId, playbackIdField.getInt(bus));
            assertEquals(path, currentPathField.get(null));
            assertTrue(bus.isLooping());

            AudioManager.playBGM("audio/bgm/music_shop.wav");
            assertEquals(firstPlaybackId + 1, playbackIdField.getInt(bus));
            assertEquals("audio/bgm/music_shop.wav", currentPathField.get(null));
        } finally {
            AudioManager.stopBGM();
            if (previousPath != null) {
                initializedField.setBoolean(null, true);
                cacheField.set(null, previousCache == null ? new AudioCache() : previousCache);
                AudioManager.playBGM(previousPath);
            }
            cacheField.set(null, previousCache);
            initializedField.setBoolean(null, wasInitialized);
            AudioManager.setMuted(wasMuted);
        }
    }
}
