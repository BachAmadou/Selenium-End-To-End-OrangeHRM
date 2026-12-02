package com.orangeHRM.test;

import org.testng.annotations.Test;

import com.orangeHRM.base.BaseClass;
import com.orangeHRM.utilities.ExtentManager;

public class DummyClass2 extends BaseClass {

	@Test
	public void dummyTest() {
		ExtentManager.startTest("DummyTest2 Test");
		String title = getDriver().getTitle();
		ExtentManager.logStep("Verify the Title");
		assert title.equals("OrangeHRM") : "Test Failed - Title is Not Matching";
		
		System.out.println("Test Passed - Title is Matching");
		ExtentManager.logStep("Validation successful");
	}
}
