package com.orangeHRM.test;

import org.testng.SkipException;
import org.testng.annotations.Test;

import com.orangeHRM.base.BaseClass;
import com.orangeHRM.utilities.ExtentManager;

public class DummyClass extends BaseClass {

	@Test
	public void dummyTest() {
		ExtentManager.startTest("DummyTest1 Test"); // lesson: extent report
		String title = getDriver().getTitle();
		ExtentManager.logStep("Verify the Test"); // lesson: extent report
		assert title.equals("OrangeHRM") : "Test Failed - Title is Not Matching";
		
		System.out.println("Test Passed - Title is Matching");
		ExtentManager.logSkip("This case is skipped");
		throw new SkipException("Skipping the test as part of Testing");
	}
}
