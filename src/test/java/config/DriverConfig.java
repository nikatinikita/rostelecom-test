package config;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.WebDriverRunner;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

public class DriverConfig {

    public static void setup(String appPackage, String appActivity) {
        Configuration.timeout = 12_000;
        String appiumUrl = getEnvOrDefault("APPIUM_URL", "http://127.0.0.1:4723");
        String deviceName = getEnvOrDefault("DEVICE_NAME", "emulator-5554");

        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setDeviceName(deviceName);
        options.setAutomationName("UiAutomator2");
        options.setAppPackage(appPackage);
        options.setAppActivity(appActivity);
        options.setNoReset(false);
        options.setAutoGrantPermissions(true);
        options.setNewCommandTimeout(Duration.ofSeconds(120));

        try {
            AndroidDriver driver = new AndroidDriver(
                    new URL(appiumUrl), options
            );
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            WebDriverRunner.setWebDriver(driver);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Неверный URL Appium сервера", e);
        }
    }

    private static String getEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value;
    }

    public static void tearDown() {
        if (WebDriverRunner.hasWebDriverStarted()) {
            WebDriverRunner.getWebDriver().quit();
        }
    }
}
