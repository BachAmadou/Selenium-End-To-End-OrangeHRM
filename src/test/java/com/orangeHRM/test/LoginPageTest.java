package com.orangeHRM.test;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.orangeHRM.base.BaseClass;
import com.orangeHRM.pages.HomePage;
import com.orangeHRM.pages.LoginPage;
import com.orangeHRM.utilities.ExtentManager;

public class LoginPageTest extends BaseClass {
	
	private LoginPage loginPage;
	private HomePage homePage;
	
	@BeforeMethod
	public void setupPages() {
		loginPage = new LoginPage(getDriver());
		homePage = new HomePage(getDriver());
	}
	
	@Test
	public void verifyValidLoginTest() {
		ExtentManager.startTest("Valid Login Test"); // lesson: extent report
		ExtentManager.logStep("Navigating to Login Page entering username and password");
		System.out.println("Running testMethod1 on thread: " + Thread.currentThread().getId());
		loginPage.login("admin", "admin123");
		ExtentManager.logStep("Verify Admin tab is visible or not");
		Assert.assertTrue(homePage.isAdminTabVisible(), "Admin tab should be visible after successfull login");
		ExtentManager.logStep("Validation successful");
		homePage.logout();
		ExtentManager.logStep("Logged out successfully!");
		staticWait(3);
	}
	
	@Test
	public void invalidLoginTest() {
		ExtentManager.startTest("Invalid Login Test"); // lesson: extent report
		System.out.println("Running testMethod2 on thread: " + Thread.currentThread().getId());
		ExtentManager.logStep("Navigating to Login Page entering username and password");
		loginPage.login("admin", "admin");
		String expectedErrorMsg = "Invalid credentials";
		Assert.assertTrue(loginPage.verifyErrorMessage(expectedErrorMsg), "Test Failed Invalid Error Message");
		ExtentManager.logStep("Validation successful");
		ExtentManager.logStep("Logged out successfully!");
	}

}





























