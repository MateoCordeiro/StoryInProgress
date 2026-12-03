package com.revature;

import com.revature.pom.HomePage;
import com.revature.pom.LoginPage;
import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

// SHARED FILE: one runner for the whole team. Each POM gets a static field here.
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.revature")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "pretty,html:reports/cucumber-report.html,junit:reports/cucumber-report.xml")
public class TestRunner {

    public static final String BASE_URL = "http://localhost:8080";

    public static WebDriver driver = null;
    public static LoginPage loginPage;
    public static HomePage homePage;

    @BeforeAll
    public static void setup() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
        loginPage = new LoginPage(driver);
        homePage = new HomePage(driver);
    }

    @AfterAll
    public static void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
