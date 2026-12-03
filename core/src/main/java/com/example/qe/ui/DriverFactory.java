package com.example.qe.ui;

import com.example.qe.core.CoreConfig;
import com.example.qe.core.Modules;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Creates browser sessions for UI scenarios. Requires the {@code ui} module.
 *
 * <p>Chrome runs headless unless {@code stc.ui.headless=false}. Selenium Manager
 * resolves the matching driver. A remote grid can be added here later without
 * changing team code.
 */
public final class DriverFactory {
    private DriverFactory() {
    }

    public static WebDriver create() {
        Modules.fromConfig().require(Modules.UI);
        ChromeOptions options = new ChromeOptions();
        if (CoreConfig.get().flag("stc.ui.headless", true)) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1280,900", "--no-sandbox", "--disable-dev-shm-usage");
        return new ChromeDriver(options);
    }
}
