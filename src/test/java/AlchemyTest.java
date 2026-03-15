import config.DriverConfig;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import screen.AlchemyScreen;

public class AlchemyTest {

    private static final Logger log = LoggerFactory.getLogger(AlchemyTest.class);
    private static final int EXPECTED_HINTS = 4;

    private AlchemyScreen alchemyScreen;

    @BeforeEach
    void setUp() {
        try {
            DriverConfig.setup(
                    "com.ilyin.alchemy",
                    "com.ilyin.alchemy/com.ilyin.app_google_core.GoogleAppActivity"
            );
            alchemyScreen = new AlchemyScreen();
            log.info("Application started successfully");
        } catch (Exception e) {
            log.error("Failed to start application: {}", e.getMessage());
            throw e;
        }
    }

    @Test
    void testGetHintFromAd() {
        log.info("Step 1: Click Play button");
        alchemyScreen.clickPlayButton();
        log.info("Play button clicked");

        log.info("Step 2: Open hints menu");
        alchemyScreen.clickAddHintsButton();
        log.info("Hints menu opened");

        log.info("Step 3: Watch ad to get hint");
        alchemyScreen.watchAdForHint();
        log.info("Ad watched, hint received");

        log.info("Step 4: Check hints count");
        int hintsCount = alchemyScreen.getHintsCount();

        log.info("Current hints count: {}", hintsCount);
        log.info("Expected hints count: {}", EXPECTED_HINTS);

        Assertions.assertEquals(
                EXPECTED_HINTS,
                hintsCount,
                String.format("Expected %d hints after watching ad, but got %d",
                        EXPECTED_HINTS, hintsCount)
        );
    }

    @AfterEach
    void tearDown() {

        try {
            DriverConfig.tearDown();
        } catch (Exception e) {
            log.error("Failed to close driver: {}", e.getMessage());
        }
    }
}