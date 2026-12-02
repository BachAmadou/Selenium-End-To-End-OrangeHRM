package com.orangeHRM.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.orangeHRM.base.BaseClass;
import com.orangeHRM.pages.HomePage;
import com.orangeHRM.pages.LoginPage;
import com.orangeHRM.utilities.ExtentManager;

public class HomePageTest extends BaseClass{
	
private LoginPage loginPage;
private HomePage homePage;

@BeforeMethod
public void setupPage() {
	
	loginPage = new LoginPage(getDriver());
	homePage = new HomePage(getDriver());
}

@Test
public void verifyOrangeHRMLogo() {
	ExtentManager.startTest("Home Page Verify Logo Test"); // lesson: extent report
	ExtentManager.logStep("Navigating to Login Page entering username and password");	
	loginPage.login("admin", "admin123");
	ExtentManager.logStep("Verify Logo is visible or not");
	Assert.assertTrue(homePage.verifyOrangeHRMlogo(), "Logo is visible");
	ExtentManager.logStep("Validation successful");
	ExtentManager.logStep("Logged out successfully!");
}

}


















