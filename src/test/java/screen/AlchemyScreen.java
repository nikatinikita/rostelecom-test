package screen;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

import static com.codeborne.selenide.Selenide.sleep;
import static com.codeborne.selenide.appium.SelenideAppium.$;

public class AlchemyScreen {

    private static final Logger log = LoggerFactory.getLogger(AlchemyScreen.class);

    private static final String BOUNDS_MIDDLE_SKIP = "[975,627][1059,711]";
    private static final SelenideElement CLOSE_BUTTON = $(AppiumBy.xpath("//android.widget.RelativeLayout[@content-desc=\"pageIndex: 3\"]/android.widget.FrameLayout/android.widget.FrameLayout/android.view.ViewGroup/android.view.ViewGroup/android.view.ViewGroup[1]/android.widget.ImageView"));


    /**
     * Click the "Play" button in the main menu
     */
    public void clickPlayButton() {
        sleep(2000);

        try {
            SelenideElement playButton = $(AppiumBy.xpath("//*[contains(@text, 'Play')]"));

            if (playButton.is(Condition.visible, Duration.ofSeconds(5))) {
                playButton.click();
                sleep(2000);
                return;
            }
        } catch (Exception e) {
            log.error("Could not find 'Play' button: {}", e.getMessage());
        }

        throw new RuntimeException("Play button not found");
    }

    /**
     * Click the "Add hints" button
     */
    public void clickAddHintsButton() {
        sleep(2000);

        try {
            SelenideElement addHintsButton = $(AppiumBy.xpath(
                    "//android.view.View[1]/android.view.View[1]/android.view.View[2]"
            ));

            if (addHintsButton.is(Condition.visible, Duration.ofSeconds(5))) {
                addHintsButton.click();
                sleep(2000);
                return;
            }
        } catch (Exception e) {
            log.error("Could not find hints button: {}", e.getMessage());
        }

        throw new RuntimeException("Add hints button not found");
    }

    /**
     * Get a hint by watching an advertisement
     */
    public void watchAdForHint() {

        int maxAttempts = 5;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            log.info("Attempt {} to watch ad", attempt);
            sleep(3000);

            try {
                AndroidDriver driver = (AndroidDriver) WebDriverRunner.getWebDriver();

                int x = 767;
                int y = 830;

                PointerInput finger = new PointerInput(
                        PointerInput.Kind.TOUCH, "finger"
                );
                Sequence tap = new Sequence(finger, 0);
                tap.addAction(finger.createPointerMove(java.time.Duration.ZERO,
                        PointerInput.Origin.viewport(), x, y));
                tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
                tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

                driver.perform(List.of(tap));
                ;
                sleep(2000);

                if (!isHintsDialogVisible()) {
                    closeFullScreenDialog();
                    handleAds();
                    sleep(2000);
                    return;
                } else {
                    sleep(2000);
                    clickAddHintsButton();
                }

            } catch (Exception e) {

                try {
                    sleep(2000);
                    clickAddHintsButton();
                } catch (Exception ex) {
                    log.error("Could not retry: {}", ex.getMessage());
                }
            }
        }

        throw new RuntimeException("Could not watch ad after " + maxAttempts + " attempts");
    }

    /**
     * Process advertisement and determine ad type
     */
    private void handleAds() {
        sleep(3000);

        // Check ad type by presence of ProgressBar
        boolean isSmallAds = checkForMultiAdsIndicator();

        if (isSmallAds) {
            handleMultiAds();
        } else {
            handleLargeAd();
        }

    }

    /**
     * Check for multi-ads indicator (ProgressBar at the top)
     */
    private boolean checkForMultiAdsIndicator() {
        try {

            SelenideElement progressBar = $(AppiumBy.xpath(
                    "//android.widget.ProgressBar[@bounds='[13,13][533,18]']"
            ));

            boolean found = progressBar.is(Condition.visible, Duration.ofSeconds(3));
            log.info("Multi-ads indicator found: {}", found);
            return found;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Handle two ads in sequence
     */
    private void handleMultiAds() {
        sleep(10000);

        log.info("Skipping first ad");
        clickSkipButton();
        sleep(3000);

        log.info("Waiting 10 seconds for second multi-ad");
        sleep(10000);

        log.info("Skipping second ad");
        clickSkipButton();
        sleep(5000);

        log.info("Closing multi-ads");
        clickFinalCloseButton();
    }

    /**
     * Handle a single large ad
     */
    private void handleLargeAd() {
        sleep(40000);

        clickFinalCloseButton();
    }

    /**
     * Click Skip button based on ad type
     */
    private void clickSkipButton() {

        try {
            boolean isYandexAds = checkForYandexAdsLogo();

            if (isYandexAds) {
                clickSkipAtPosition();
            } else {
                clickFinalCloseButton();
            }

        } catch (Exception e) {
            log.error("Could not click Skip: {}", e.getMessage());
        }
    }

    /**
     * Check for Yandex ADs logo presence
     */
    private boolean checkForYandexAdsLogo() {
        try {
            SelenideElement yandexLogo = $(AppiumBy.xpath(
                    "//android.widget.ImageView[@bounds='[42,1094][252,1147]']"
            ));

            boolean found = yandexLogo.is(Condition.visible, Duration.ofSeconds(2));
            log.info("Yandex ADs logo found: {}", found);
            return found;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Click Skip at specific position
     */
    private void clickSkipAtPosition() {
        try {
            SelenideElement skipButton = $(AppiumBy.xpath(
                    "//android.widget.ImageView[@bounds='" + BOUNDS_MIDDLE_SKIP + "']"
            ));

            if (skipButton.is(Condition.visible, Duration.ofSeconds(2))) {
                log.info("Found Skip at {}, clicking", BOUNDS_MIDDLE_SKIP);
                skipButton.click();
                sleep(2000);
            } else {
                log.info("Skip not found at {}", BOUNDS_MIDDLE_SKIP);
            }

        } catch (Exception e) {
            log.error("Could not click Skip at {}: {}", BOUNDS_MIDDLE_SKIP, e.getMessage());
        }
    }

    /**
     * Click the final close button
     */
    private void clickFinalCloseButton() {

        try {

            CLOSE_BUTTON.shouldBe(Condition.visible, Duration.ofSeconds(5)).click();

            sleep(1000);

        } catch (Exception e) {
            log.error("Could not click Close button: {}", e.getMessage());
            throw new RuntimeException("Failed to click close button", e);
        }
    }

    /**
     * Check if hints dialog is visible
     */
    private boolean isHintsDialogVisible() {
        try {
            SelenideElement dialog = $(AppiumBy.xpath("//*[contains(@text, 'Get hints')]"));
            return dialog.is(Condition.visible, Duration.ofSeconds(2));
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Close "Got it" dialog if present
     */
    private void closeFullScreenDialog() {
        try {
            sleep(2000);
            SelenideElement gotItButton = $(AppiumBy.xpath(
                    "//*[contains(@text, 'Got it') or contains(@text, 'OK')]"
            ));

            if (gotItButton.is(Condition.visible, Duration.ofSeconds(3))) {
                gotItButton.click();
                sleep(2000);
            }
        } catch (Exception e) {
            log.info("No 'Got it' dialog found");
        }
    }

    /**
     * Get current hints count
     */
    public int getHintsCount() {
        sleep(3000);

        try {
            SelenideElement numberElement = $(AppiumBy.xpath(
                    "//android.widget.TextView[@package='com.ilyin.alchemy' and @text='4']"
            ));

            if (numberElement.is(Condition.visible, Duration.ofSeconds(5))) {
                String text = numberElement.getText();
                int count = Integer.parseInt(text);
                log.info("Current hints count: {}", count);
                return count;
            }
        } catch (Exception e) {
            log.error("Could not get hints count: {}", e.getMessage());
        }

        throw new RuntimeException("Could not read hints count");
    }
}