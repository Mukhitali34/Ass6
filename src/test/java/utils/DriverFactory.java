package utils;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

public class DriverFactory {

    public enum RunMode {
        LOCAL,
        BROWSERSTACK
    }

    public static WebDriver createDriver() {
        RunMode mode = RunMode.valueOf(System.getProperty("runMode", "LOCAL").toUpperCase());
        String browser = System.getProperty("browser", "chrome").toLowerCase();

        if (mode == RunMode.BROWSERSTACK) {
            return createBrowserStackDriver(browser);
        }
        return createLocalDriver(browser);
    }

    private static WebDriver createLocalDriver(String browser) {
        switch (browser) {
            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                return new FirefoxDriver();
            case "edge":
                WebDriverManager.edgedriver().setup();
                return new EdgeDriver();
            case "chrome":
            default:
                WebDriverManager.chromedriver().setup();
                return new ChromeDriver();
        }
    }

    private static WebDriver createBrowserStackDriver(String browser) {
        try {
            String username = System.getProperty("bs.username");
            String accessKey = System.getProperty("bs.accessKey");
            String hubUrl = "https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub";

            DesiredCapabilities caps = new DesiredCapabilities();
            caps.setCapability(CapabilityType.BROWSER_NAME, browser);
            caps.setCapability("name", System.getProperty("bs.sessionName", "Assignment 6 Tests"));

            // Simple defaults; you can override via -Dbs.os, -Dbs.osVersion, -Dbs.browserVersion
            caps.setCapability("os", System.getProperty("bs.os", "Windows"));
            caps.setCapability("osVersion", System.getProperty("bs.osVersion", "11"));
            caps.setCapability("browserVersion", System.getProperty("bs.browserVersion", "latest"));

            Map<String, Object> browserstackOptions = new HashMap<>();
            browserstackOptions.put("seleniumVersion", "4.18.0");
            caps.setCapability("bstack:options", browserstackOptions);

            return new RemoteWebDriver(new URL(hubUrl), caps);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create BrowserStack remote driver", e);
        }
    }
}
