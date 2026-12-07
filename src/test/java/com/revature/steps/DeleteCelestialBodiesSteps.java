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
    @Given("{Name} exists with specific{correctType}")
    public void existsInFile(String name, String correctType){
        boolean givenType=homePage.hasRow(correctType.toLowerCase(),name);
        Assertions.assertTrue(givenType,"Should exist with given type and data");
    }
    @When("User inputs {Name} to delete with given {incorrectType}")
    public void inputIncorrectInfo(String name, String incorrectType){
        homePage.deletionAttempt(incorrectType,name);
    }
    @Then("Alert user that given body was an incorrect body type")
    public void alertIncorrectType(){
        boolean alerted=homePage.clicksDelete();
        Assertions.assertFalse(alerted,"Deletion occured, error");
    }
    @Given("{Name} exists with given {correctType}")
    public void properNameExists(String Name, String correctType){
        boolean exists= homePage.hasRow(correctType.toLowerCase(),Name);
        Assertions.assertTrue(exists,"Does not exist in given data");
    }
    @When("User inputs {Name} to delete with given {correctType}")
    public void deletionAttempt(String Name,String correctType){
        homePage.deletionAttempt(correctType.toLowerCase(),Name);
    }
    @Then("Delete given body from the database")
    public void didDelete(){
        boolean deleted=homePage.clicksDelete();
        Assertions.assertTrue(deleted,"Did not delete for some reason");
    }

    @Given("{User} is logged in")
    public void userLogged(String User){
        //something else to check for given User?
        homePage.waitUntilLoaded();
    }
    @When("{Name} input belongs to {SecondUser}")
    public void secondUser(String Name, String SecondUser){
        //login info for secondUser
    }
    @Then ("Alert that deletion attempt failed")
    public void attemptDeleteOtherUser(){
        //do deletion attempt in next bracket I think?
    Assertions.assertNotNull(homePage.readAndAcceptAlert());
    }
    //do I add the stuff for logging in as a different person?



    
}
