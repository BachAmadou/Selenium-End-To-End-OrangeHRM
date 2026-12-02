package com.orangeHRM.utilities;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

// To deals with EXTENT REPORT
public class ExtentManager {
	
	private static ExtentReports extent;
	private static ThreadLocal<ExtentTest> test = new ThreadLocal<>(); // defines the test to be run on the extent report
	private static Map<Long, WebDriver> driverMap = new HashMap<>();

	// Initialize the Extent Report
	public static ExtentReports getReporter() {
		if(extent == null) {
			String reportPath = System.getProperty("user.dir") + "/src/test/resources/ExtentReport/ExtentReport.html";
			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
			spark.config().setReportName("Automation Test Report");
			spark.config().setDocumentTitle("OrangeHRM Report");
			spark.config().setTheme(Theme.DARK);
			
			extent = new ExtentReports();
			extent.attachReporter(spark); // this attached the report to the path to the extend report folder
			
			// Adding some system information
			extent.setSystemInfo("Operation System", System.getProperty("os.name"));
			extent.setSystemInfo("Java version", System.getProperty("java.version"));
			extent.setSystemInfo("User Name", System.getProperty("user.name"));	
		}
		return extent;
	}
	
	// Start the Test
	public static ExtentTest startTest(String testName) {
		ExtentTest extentTest = getReporter().createTest(testName);
		test.set(extentTest);
		return extentTest;
	}
	
	// End the Test
	public static void endTest() {
		getReporter().flush();
	}
	
	// Get current Thread's test name
	public static ExtentTest getTest() {
		return test.get();
	}
	
	// Method to get the name of the current test
	public static String getTestName() {
		ExtentTest currentTest = getTest();
		if(currentTest != null) {
			return currentTest.getModel().getName();
		} else {
			return "No test is currently active for this thread";
		}
	}
	
	// Log a step with informational message
	public static void logStep(String logMessage) {
		getTest().info(logMessage);
	}
	
	// Log a step validation with a SCREENSHOT
	public static void logStepWithScreenshot(WebDriver driver, String logMessage, String screenShotMessage) {
		getTest().pass(logMessage);
		
		// Screenshot method
		attachScreenshot(driver, screenShotMessage);
	}
	
	// Log a failure test
	public static void logFailure(WebDriver driver, String logMessage, String screenShotMessage) {
		String colorMessage = String.format("<span style='color:red;'>%s<span>", logMessage);
		getTest().fail(colorMessage);
		
		// Screenshot method
		attachScreenshot(driver, screenShotMessage);
	}
	
	// Log a skip  test
	public static void logSkip(String logMessage) {
		String colorMessage = String.format("<span style='color:orange;'>%s<span>", logMessage);
		getTest().skip(logMessage);
	}
	
	
	// Take a screenshot with date and time in the file
	public static String takeScreenshot(WebDriver driver, String screenshotName) {
		TakesScreenshot ts = (TakesScreenshot)driver;
		File src = ts.getScreenshotAs(OutputType.FILE);
		
		// Format date and time for file name
		String timeStamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new Date());
		
		// Saving the screenshot to a file
		String dest = System.getProperty("user.dir") + "/src/test/resources/screenshots"+screenshotName + "_"+ timeStamp + ".png";
	
		// Copy it to new destination
		File finalPath = new File(dest);
		try {
			FileUtils.copyFile(src, finalPath);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		// Convert the screenshot into a Base64 for embedding in the report
		String base64Format = convertToBase64(src);
		return base64Format;
	}
	
	// Convert screenshot to Base64 format
	public static String convertToBase64(File screenShotFile) {
		String base64Format = "";
		
		// Read the file content into a byte array
		try {
			byte[] fileContent = FileUtils.readFileToByteArray(screenShotFile);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		// Convert the byte array to a Base64 String
		return base64Format;
	}
	
	
	// Attach the screenshot to the report using base64
	public static void attachScreenshot(WebDriver driver, String message) {
		try {
			String screenShotBase64 = takeScreenshot(driver, getTestName());
			getTest().info(message, com.aventstack.extentreports.MediaEntityBuilder.createScreenCaptureFromBase64String(screenShotBase64).build());
		} catch (Exception e) {
			getTest().fail("Failed to attached screenshot" +  message);
			e.printStackTrace();
		}
	}

	// Register WebDriver for current Thread
	public static void registerDriver(WebDriver driver) {
		driverMap.put(Thread.currentThread().getId(), driver);
	}
	
	
	
	
	
	
	
}
