package testSelenium;

import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.BeforeClass;

import java.awt.AWTException;
import java.awt.HeadlessException;
import java.io.IOException;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;
import org.testng.annotations.AfterClass;

public class GmoTest {
	WebDriver wd = null;
	WebElement we = null;
	String actual, expected;
	
	@Parameters({"Browser","Headless"})
	@BeforeClass
	public void beforeClass(@Optional("edge") String browser, @Optional("false") Boolean bHeadless) {
		if (browser.equalsIgnoreCase("firefox")) {
			FirefoxOptions firefoxOptions = new FirefoxOptions();
			if (bHeadless == true)
				firefoxOptions.addArguments("-headless");
			wd = new FirefoxDriver(firefoxOptions);
		}
		if (browser.equalsIgnoreCase("chrome")) {
			ChromeOptions chromeOptions = new ChromeOptions();
			if (bHeadless == true)
				chromeOptions.addArguments("--headless=new");
			wd = new ChromeDriver(chromeOptions);
		}
		if (browser.equalsIgnoreCase("edge")) {
			EdgeOptions edgeOptions = new EdgeOptions();
			if (bHeadless == true)
				edgeOptions.addArguments("--headless=new");
			wd = new EdgeDriver(edgeOptions);
		}
		wd.manage().window().maximize();
		wd.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));
	}

	@AfterClass
	public void afterClass() {
		wd.quit();
	}

	@Test(priority = 1)
	public void testLaunchGMO() throws HeadlessException, IOException, AWTException {
		wd.get("http://demo.borland.com/gmopost/");
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		actual = wd.getTitle();
		expected = "Welcome to Green Mountain Outpost";
		Assert.assertEquals(actual, expected);
	}
	@Test(priority = 2, enabled = false)
	public void testGmoSite() throws Exception {
		 
		we = wd.findElement(By.name("bAbout"));
		we.click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		actual = wd.getTitle();
		expected = "About This Site";
		Assert.assertEquals(actual, expected);
		wd.navigate().back();
	}

	@Test(priority = 3, enabled = false)
	public void testBrowserPage() throws Exception {
		 
		we = wd.findElement(By.xpath("//input[@value='Browser Test Page']"));
		we.click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		actual = wd.getTitle();
		expected = "Browser Test Page";
		Assert.assertEquals(actual, expected);
		wd.navigate().back();
	}
	@Test(priority = 4)
	public void testEnterGmoOnline() throws Exception {
		 
		we = wd.findElement(By.cssSelector("[value='Enter GMO OnLine']"));
		we.click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		we = wd.findElement(By.xpath("//table/tbody/tr/td[1]/h1"));
		actual= we.getText();
		expected = "OnLine Catalog";
		Assert.assertEquals(actual, expected);
	}
	
	@DataProvider(name = "dpCatalogData")
	public Object[][] dpCatalog() {
		return new Object[][]{
			new Object[]{"External Frame Backpack", "2"}, 
			new Object[]{"Glacier Sun Glasses", "3"}
			};
	}
	@Test(priority = 6, dataProvider = "dpCatalogData")
	public void testCatalog(String[] item) throws HeadlessException, IOException, AWTException{
		 
		String xpath = "//strong[normalize-space(text())='" + item[0] + "']/../../following-sibling::*[last()]/descendant::input";
		System.out.println(item[0] + "=" + item[1]);
		WebElement OrderQty = wd.findElement(By.xpath(xpath));
		OrderQty.clear();
		OrderQty.sendKeys(item[1]);
	}
	
	
	@Test(priority = 9)
	public void testPlaceOrder() throws HeadlessException, IOException, AWTException{
		 
		wd.findElement(By.name("bSubmit")).click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));;
		actual = wd.getTitle();
		expected = "Place Order";
		Assert.assertEquals(actual, expected);
	}
	@Test(priority = 10)
	public void testProceedWithOrder() throws HeadlessException, IOException, AWTException{
		 
		wd.findElement(By.name("bSubmit")).click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		actual = wd.getTitle();
		expected = "Billing Information";
		Assert.assertEquals(actual, expected);
	}
	@DataProvider
	public Object[][] dpAddress() {
		return new Object[][]{new Object[]{"abc", "ecity", "blr", "ktk", "12345", "1234567890", "abc@abc.com"}};
	}
	@Test(priority = 11, dataProvider = "dpAddress")
	public void testBillingInfo(String[] billAddress) throws Exception {
		 
		wd.findElement(By.name("billName")).sendKeys(billAddress[0]);
		wd.findElement(By.name("billAddress")).sendKeys(billAddress[1]);
		wd.findElement(By.name("billCity")).sendKeys(billAddress[2]);
		wd.findElement(By.name("billState")).sendKeys(billAddress[3]);
		wd.findElement(By.name("billZipCode")).sendKeys(billAddress[4]);
		wd.findElement(By.name("billPhone")).sendKeys(billAddress[5]);
		wd.findElement(By.name("billEmail")).sendKeys(billAddress[6]);
		String cardSelected = selectCard();
		System.out.println("In testBillingInfo method / Card selected: " + cardSelected);
		Thread.sleep(1000);
		if (cardSelected.equalsIgnoreCase("amex")) {
			wd.findElement(By.name("CardNumber")).sendKeys("123456789012345");
		} else {
			wd.findElement(By.name("CardNumber")).sendKeys("1234567890123456");
		}
		wd.findElement(By.name("CardDate")).sendKeys("12/25");
		wd.findElement(By.name("shipSameAsBill")).click();
		wd.findElement(By.xpath("//input[@value='Place The Order']")).click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		Assert.assertEquals(wd.getTitle(), "OnLine Store Receipt");
	}
	@Test(priority = 12, dependsOnMethods = "testBillingInfo", alwaysRun = false)
	public void testStoreReceipt() throws Exception {
		 
		wd.findElement(By.cssSelector("[value='Return to Home Page']")).click();
		wd.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(5));
		Assert.assertEquals(wd.getTitle(), "Welcome to Green Mountain Outpost");
	}
	
	//Utility Methods
	private String selectCard() throws Exception {
		int rnd = (int) (Math.random() * 3);
		we=wd.findElement(By.cssSelector("select[name='CardType']>option:nth-child(" + rnd + ")"));
		String selectedCard=we.getDomAttribute("value");
		System.out.println("In select card method / Card selected: " + selectedCard);
		we.click();
		return selectedCard;
	}
}
