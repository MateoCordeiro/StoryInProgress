package com.revature.pom;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static com.revature.TestRunner.BASE_URL;

// SHARED FILE: US3 owns the viewing methods below. US4 (create) and US5 (delete) add their own methods here.
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    @FindBy(id = "greeting")
    private WebElement greeting;

    @FindBy(id = "celestialTable")
    private WebElement celestialTable;
    @FindBy(id ="deleteInput")
    private WebElement deletionInput;

    @FindBy(id="deleteButton")
    private WebElement deletionButton;

    @FindBy(id="locationSelect")
    private WebElement buttonType;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        PageFactory.initElements(driver, this);
    }

    public void open() {
        driver.get(BASE_URL + "/planetarium");
    }

    // ---------- US3: viewing ----------

    // Waits until the browser has landed on the home page (title "Home")
    public void waitUntilLoaded() {
        wait.until(ExpectedConditions.titleIs("Home"));
    }

    public String getGreeting() {
        return greeting.getText();
    }

    // The table fills in AFTER the page loads (fetch calls), so keep checking until the row shows up or time runs out
    public boolean waitForRow(String type, String name) {
        try {
            wait.ignoring(StaleElementReferenceException.class)
                .until(d -> hasRow(type, name));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Checks the table right now. Column 1 = type (planet/moon), column 3 = name
    public boolean hasRow(String type, String name) {
        List<WebElement> rows = celestialTable.findElements(By.tagName("tr"));
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 3
                    && cells.get(0).getText().equals(type)
                    && cells.get(2).getText().equals(name)) {
                return true;
            }
        }
        return false;
    }

    // US4: create planets and moons

    public void createPlanet(String name, Path image) {
        selectBodyType("planet");
        fillTextField("planetNameInput", name);
        submitCreationForm("planetImageInput", image);
    }

    public void createMoon(String name, String planetId, Path image) {
        selectBodyType("moon");
        fillTextField("moonNameInput", name);
        fillTextField("orbitedPlanetInput", planetId);
        submitCreationForm("moonImageInput", image);
    }

    private void selectBodyType(String type) {
        WebElement dropdown = wait.until(
                ExpectedConditions.elementToBeClickable(By.id("locationSelect"))
        );
        new Select(dropdown).selectByValue(type);
    }

    private void fillTextField(String fieldId, String value) {
        WebElement field = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id(fieldId))
        );
        field.clear();
        if (!value.isEmpty()) {
            field.sendKeys(value);
        }
    }

    private void submitCreationForm(String imageFieldId, Path image) {
        WebElement imageField = driver.findElement(By.id(imageFieldId));
        imageField.clear();
        if (image != null) {
            imageField.sendKeys(image.toAbsolutePath().toString());
        }

        By submitButton = By.cssSelector("#inputContainer .submit-button");
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public String getOwnerId(String type, String name) {
        return waitForRowCells(type, name).get(3).getText();
    }

    public String getPlanetId(String name) {
        return waitForRowCells("planet", name).get(1).getText();
    }

    private List<WebElement> waitForRowCells(String type, String name) {
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            for (WebElement row : celestialTable.findElements(By.tagName("tr"))) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (cells.size() >= 4
                        && cells.get(0).getText().equals(type)
                        && cells.get(2).getText().equals(name)) {
                    return cells;
                }
            }
            return null;
        });
    }

    public String firstOwnedPlanetId() {
        waitUntilLoaded();
        return wait.until(d -> {
            for (WebElement row : celestialTable.findElements(By.tagName("tr"))) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (cells.size() >= 2 && cells.get(0).getText().equals("planet")) {
                    return cells.get(1).getText();
                }
            }
            return null;
        });
    }

    public List<List<String>> getSeededTableRows() {
        waitUntilLoaded();
        // Both test accounts have a seed moon. Moons load in a second request after planets.
        wait.until(d -> !celestialTable.findElements(By.xpath(".//tr/td[1][text()='moon']")).isEmpty());
        return celestialTable.findElements(By.cssSelector("tr:has(td)")).stream()
                .map(row -> row.findElements(By.tagName("td")).stream()
                        .limit(4).map(WebElement::getText).toList())
                .toList();
    }

    public String readAndAcceptAlert() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            String message = alert.getText();
            alert.accept();
            return message;
        } catch (TimeoutException e) {
            return null;
        }
    }

    public String getDisplayedImageSource(String type, String name) {
        WebElement image = waitForRowCells(type, name).get(4).findElement(By.tagName("img"));
        wait.until(d -> image.isDisplayed() && Integer.parseInt(image.getDomProperty("naturalWidth")) > 0);
        return image.getDomAttribute("src");
    }

    public void logOut() {
        wait.until(ExpectedConditions.elementToBeClickable(By.id("logoutButton"))).click();
        wait.until(ExpectedConditions.titleIs("Planetarium Login"));
    }

    public void deletionAttempt(String type,String name){
        deletionInput.sendKeys(name);
        //check the deletebutton
        String deleteType=buttonType.getAttribute("value");//i think that gets the value for it?
        if(!(deleteType.toLowerCase().equals(type))){
         //find out way to change thing
            List<WebElement> optionSelect=driver.findElements(By.tagName("option"));
            if(optionSelect.get(0).getText().equals(type.toLowerCase())){
                optionSelect.get(0).click();
            }
            else{
                optionSelect.get(1).click();
            }
        }
        //this should set everything up for us
    }
    //this next method actually clicks the delete method itself
    public boolean clicksDelete(){
        boolean deleteWorked=false;
        //Need some way to check for bad http requests?
        //Actually could check if the item exists in the given item as has row, false if neither, then delete, checking if either one
        String valueToDelete=deletionInput.getText();
        boolean isMoon=hasRow("moon",valueToDelete);
        boolean isPlanet=hasRow("planet", valueToDelete);
        if(!isPlanet&&!isMoon){//not in list at all
            return false;
        }
        //click to delete
        deletionButton.click();

        if(isMoon){
            if(!hasRow("moon",valueToDelete)){
                deleteWorked=true;
            }
        }
        else{
            if(!hasRow("planet",valueToDelete)){
                deleteWorked=true;
            }
        }
        return deleteWorked;
        //should return the given value there, true if properly deleted, false otherwise
    }
}
