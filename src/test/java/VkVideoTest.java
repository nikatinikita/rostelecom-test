import config.DriverConfig;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import screen.VkVideoScreen;

import static org.junit.jupiter.api.Assertions.*;

class VkVideoTest {

    private static final Logger log = LoggerFactory.getLogger(VkVideoTest.class);

    private VkVideoScreen screen;

    @BeforeEach
    void setup() {
        DriverConfig.setup(
                "com.vk.vkvideo",
                "com.vk.video.screens.main.MainActivity"
        );

        screen = new VkVideoScreen();

        log.info("Application started successfully");
    }

    @Test
    void testVideoPlayback() {

        log.info("===== TEST: Video Playback =====");

        log.info("Step 1: Skip onboarding");
        screen.skipOnboardingIfPresent();

        log.info("Step 2: Open first video");
        screen.openFirstVideo();

        log.info("Step 3: Verify video is playing");
        boolean isPlaying = screen.isVideoPlaying();

        log.info("Video playing: {}", isPlaying);

        assertTrue(isPlaying, "Video should be playing");

        log.info("Test finished successfully");
    }

    @Test
    void testVideoDoesNotPlayWithoutNetwork() {

        log.info("===== TEST: Video Without Network =====");

        log.info("Step 1: Enable airplane mode");
        screen.setAirplaneMode(true);

        log.info("Step 2: Skip onboarding");
        screen.skipOnboardingIfPresent();

        log.info("Step 3: Open first video");
        screen.openFirstVideo();

        log.info("Step 4: Verify video is NOT playing");

        boolean isPlaying = screen.isVideoPlaying();
        log.info("Video playing: {}", isPlaying);

        assertFalse(isPlaying, "Video should not play without network");

        log.info("Test finished successfully");
    }

    @AfterEach
    void tearDown() {

        try {
            screen.setAirplaneMode(false);
        } catch (Exception ignored) {

        }

        DriverConfig.tearDown();
    }
}