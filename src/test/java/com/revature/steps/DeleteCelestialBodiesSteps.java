package com.revature.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Duration;
import static com.revature.TestRunner.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class DeleteCelestialBodiesSteps {

    //maybe remove this from the features
    @Given("The Planetarium application is available")
    public void planetarium_available(){homePage.waitUntilLoaded();}//maybe include something to imply already logged in(?)

    //
    @Given("The user is logged in")
    public void isLoggedIn(){
        homePage.waitUntilLoaded();
    }
//  Name is not deleted
    @Given("{Name} is not found within the table")
    public void nameInput(String Name){
        boolean testforThere=homePage.hasRow("planet",Name)||homePage.hasRow("moon",Name);
        //what do I do for this section?
    }

    //TODO: ADD DELETE METHODS
    @When("{Name} is input by the user for deletion")
    public void nameNotFound(String Name){
        //input the element into the given table
        boolean isMoon=homePage.hasRow("moon",Name);
        boolean isPlanet=homePage.hasRow("planet",Name);
    }
    @Then("Alert user that deletion could not happen")
    public void alertDeletionFailure(){
        boolean alerted=homePage.clicksDelete();
        Assertions.assertFalse(alerted,"Deletion did not occur");
    }



    
}
