package com.orangehrm.framework.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigFactory;

@Config.Sources("classpath:config.properties")
public interface ConfigReader extends Config {

    private static ConfigReader instance;

    static ConfigReader getInstance() {
        if (instance == null) {
            instance = ConfigFactory.create(ConfigReader.class, System.getProperties(), System.getenv());
        }
        return instance;
    }

    @Key("base.url")
    String baseUrl();

    @Key("admin.username")
    String adminUsername();

    @Key("admin.password")
    String adminPassword();

    @Key("browser")
    @DefaultValue("chrome")
    String browser();

    @Key("headless")
    @DefaultValue("false")
    boolean headless();

    @Key("window.maximize")
    @DefaultValue("true")
    boolean windowMaximize();

    @Key("implicit.wait")
    @DefaultValue("10")
    int implicitWait();

    @Key("explicit.wait")
    @DefaultValue("20")
    int explicitWait();

    @Key("page.load.timeout")
    @DefaultValue("30")
    int pageLoadTimeout();

    @Key("screenshot.on.failure")
    @DefaultValue("true")
    boolean screenshotOnFailure();

    @Key("screenshot.dir")
    @DefaultValue("screenshots")
    String screenshotDir();

    @Key("extent.report.dir")
    @DefaultValue("reports/extent")
    String extentReportDir();
}
