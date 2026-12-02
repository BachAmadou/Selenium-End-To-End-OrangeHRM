package com.orangeHRM.base;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import com.orangeHRM.actiondriver.ActionDriver;
import com.orangeHRM.utilities.ExtentManager;
import com.orangeHRM.utilities.LoggerManager;

public class BaseClass {
	
	protected static Properties prop;
	//protected static WebDriver driver;
	//private static ActionDriver actionDriver;
	
	// I commented the above variables: WebDriver and ActionDriver, 
	// and integrate them in ThreadLocal. ThreadLocal allows parallel execution
	private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
	private static ThreadLocal<ActionDriver> actionDriver = new ThreadLocal<>();
	
	
	public static final Logger logger = LoggerManager.getLogger(BaseClass.class);
	
	@BeforeSuite
	public void loadConfig() throws IOException {
		// Load the configuration file
		prop = new Properties();
		FileInputStream fis = new FileInputStream("src/main/resources/config.properties");
		prop.load(fis);	
		logger.info("Config.properties file loaded");
		
		// Start the extent report
		ExtentManager.getReporter();
	}
	
	@BeforeMethod
	public void setup() throws IOException {
		System.out.println("Setting up WebDriver for: " + this.getClass().getSimpleName());
		launchBrowser();
		configureBrowser();
		staticWait(3);
		logger.info("WebDriver initialized and browser maximized");
		
		// Initialize actionDriver only once(Singleton design)
		//if(actionDriver == null) {
	//		actionDriver = new ActionDriver(driver);
	//		logger.info("ActioinDriver instance is created." + Thread.currentThread().getId());
	//	}
		
		
		// Initialize actionDriver for the current Thread
		actionDriver.set(new ActionDriver(getDriver()));
		logger.info("ActionDriver initialized for thread: " + Thread.currentThread().getId());
	}
	
	// Initialize the webDriver based on browser defined in config.properties file
	private void launchBrowser() {
		String browser = prop.getProperty("browser");
		
		if(browser.equalsIgnoreCase("chrome")) {
			logger.info("ChromeDriver instance is created");
			//driver = new ChromeDriver();
			driver.set(new ChromeDriver()); // this is for ThreadLocal (lesson: ThreadLocal)
			ExtentManager.registerDriver(getDriver()); // this is for extent manager (lesson: Extent report)
		} else if (browser.equalsIgnoreCase("firefox")) {
			//driver = new FirefoxDriver();
			driver.set(new FirefoxDriver()); // this is for ThreadLocal (lesson: ThreadLocal)
			ExtentManager.registerDriver(getDriver()); // this is for extent manager (lesson: Extent report)
			logger.info("FirefoxDriver instance is created");
		} else if (browser.equalsIgnoreCase("edge")) {
			//driver = new EdgeDriver();
			driver.set(new EdgeDriver()); // this is for ThreadLocal (lesson: ThreadLocal)
			ExtentManager.registerDriver(getDriver()); // this is for extent manager (lesson: Extent report)
			logger.info("EdgeDriver instance is created");
		} else {
			throw new IllegalArgumentException("Browser Not Supported:" + browser);
		}
	}
	
	private void configureBrowser() {
	// Implicit Wait
		int implicitWait = Integer.parseInt(prop.getProperty("implicitWait"));
		getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
	
		// Maximize the driver
		driver.get().manage().window().maximize(); //we can also use driver.get()
		
		// Navigate to the URL
		try {
			getDriver().get(prop.getProperty("url"));
		} catch (Exception e) {
			System.out.println("Failed to navigate to the url:" + e.getMessage());
		}
	}
	
	@AfterMethod
	public void tearDown() {
		if(getDriver() != null) {
			try {
				getDriver().quit();
			} catch (Exception e) {
				System.out.println("Unable to quit the browser:" + e.getMessage());
			}
		}
		logger.info("WebDriver instance is closed");
		driver.remove();
		actionDriver.remove();
		//driver = null;
		//actionDriver = null;
		ExtentManager.endTest(); // lesson: extent report
	}
	
	// Getter method for prop
	public static Properties getProp() {
		return prop;
	}
	
	/*	// Driver getter method
	public WebDriver getDriver() {
		return driver;
	}
	*/
	
	// Getter method for WebDriver
	public static WebDriver getDriver() {
		if(driver.get() == null) { // Added .get(), to get ThreadLocal
			System.out.println("WedDriver is not initialized");
			throw new IllegalStateException("WebDriver is not initialized");
		}
		return driver.get(); // Added .get() to get ThreadLocal
	}
	
	// Getter method for ActionDriver
		public static ActionDriver getActionDriver() {
			if(actionDriver.get() == null) {// Added .get(), to get ThreadLocal
				System.out.println("ActionDriver is not initialized");
				throw new IllegalStateException("ActionDriver is not initialized");
			}
			return actionDriver.get(); // Added .get(), to get ThreadLocal
		}
	
	
	// Driver setter method
	public void setDriver(ThreadLocal<WebDriver> driver) {
		this.driver = driver;
	}
	
	// Use this method when we want to pause or debug or wait a little bit more.
	public void staticWait(int seconds) {
		LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(seconds));
	}
}
