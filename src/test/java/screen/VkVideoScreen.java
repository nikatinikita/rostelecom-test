package screen;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.connection.ConnectionStateBuilder;
import org.openqa.selenium.By;

import java.time.Duration;
import java.util.logging.Logger;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.sleep;

public class VkVideoScreen {

    private static final Logger log = Logger.getLogger(VkVideoScreen.class.getName());

    private final By googleCancelBtn = By.xpath(
            "//android.widget.ImageView[@content-desc='Cancel']"
    );

    private final By skipLoginBtn = By.id("com.vk.vkvideo:id/fast_login_tertiary_btn");

    private final By offlineCloseBtn = By.id("com.vk.vkvideo:id/close_btn_left");

    private final By offlineIndicator = By.id("com.vk.vkvideo:id/offline_indicator");
    private final By noConnectionText = By.xpath(
            "//*[contains(@text,'нет подключения') " +
                    "or contains(@text,'No connection') " +
                    "or contains(@text,'Нет интернета') " +
                    "or contains(@text,'offline')]"
    );

    private boolean airplaneModeEnabled = false;

    public void skipOnboardingIfPresent() {
        sleep(2000);

        dismissBlockingPopups();

    }

    public void openFirstVideo() {
        sleep(2000);

        dismissBlockingPopups();

        try {
            SelenideElement firstVideo = $(By.id("com.vk.vkvideo:id/content"));
            if (firstVideo.is(Condition.visible, Duration.ofSeconds(5))) {
                firstVideo.click();
                sleep(3000);
                dismissBlockingPopups();
                return;
            }
        } catch (Exception e) {
            log.warning("Could not find video card: " + e.getMessage());
        }

        try {
            SelenideElement preview = $(By.id("com.vk.vkvideo:id/preview"));
            if (preview.is(Condition.visible, Duration.ofSeconds(3))) {
                preview.click();
                sleep(3000);
            }
        } catch (Exception e) {
            log.warning("Could not find video preview: " + e.getMessage());
        }
    }

    public boolean isVideoPlaying() {
        sleep(3000);

        dismissBlockingPopups();

        if (airplaneModeEnabled) {
            return isPlayingInAirplaneMode();
        }

        try {
            SelenideElement seekBar = $(By.id("com.vk.vkvideo:id/seek_bar"));
            if (seekBar.is(Condition.visible, Duration.ofSeconds(3))) {
                return true;
            }
        } catch (Exception e) {
            log.warning("seek_bar not found: " + e.getMessage());
        }

        try {
            SelenideElement videoDisplay = $(By.id("com.vk.vkvideo:id/video_display"));
            if (videoDisplay.is(Condition.visible, Duration.ofSeconds(3))) {
                return true;
            }
        } catch (Exception e) {
            log.warning("video_display not found: " + e.getMessage());
        }

        return false;
    }

    private void dismissBlockingPopups() {
        tryClick(googleCancelBtn, "Google Smart Lock cancel");
        tryClick(skipLoginBtn, "Skip login");
        tryClick(offlineCloseBtn, "Offline close (id)");
    }

    private boolean isPlayingInAirplaneMode() {

        try {
            SelenideElement offline = $(offlineIndicator);
            if (offline.is(Condition.visible, Duration.ofSeconds(3))) {
                return false;
            }
        } catch (Exception ignored) {
        }

        try {
            SelenideElement noConn = $(noConnectionText);
            if (noConn.is(Condition.visible, Duration.ofSeconds(3))) {
                return false;
            }
        } catch (Exception ignored) {
        }

        try {
            SelenideElement seekBar = $(By.id("com.vk.vkvideo:id/seek_bar"));
            if (seekBar.is(Condition.visible, Duration.ofSeconds(3))) {
                return true;
            }
        } catch (Exception ignored) {
        }

        return false;
    }

    public void setAirplaneMode(boolean enable) {
        log.info("Setting airplane mode: " + enable);

        AndroidDriver driver = (AndroidDriver) WebDriverRunner.getWebDriver();

        try {
            if (enable) {
                driver.setConnection(new ConnectionStateBuilder()
                        .withAirplaneModeEnabled()
                        .build());
                airplaneModeEnabled = true;
            } else {
                driver.setConnection(new ConnectionStateBuilder()
                        .withWiFiEnabled()
                        .withDataEnabled()
                        .build());
                airplaneModeEnabled = false;
            }
            sleep(3000);
            log.info("Airplane mode set to: " + enable);
        } catch (Exception e) {
            throw new RuntimeException("Could not set airplane mode: " + e.getMessage(), e);
        }
    }

    private void tryClick(By locator, String name) {
        try {
            SelenideElement element = $(locator);
            if (element.is(Condition.visible, Duration.ofSeconds(10))) {
                log.info("Clicking: " + name);
                element.click();
                sleep(3000);
            } else {
                log.info("Not visible, skipping: " + name);
            }
        } catch (Exception e) {
            log.info("Not found, skipping: " + name);
        }
    }
}
