package ui;

import static org.testng.Assert.*;

import java.time.Duration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;
import pages.LoginPage;
import pages.RegisterPage;
import pages.UserCrudPage;

public class MusicWebSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;
    private String baseUrl;
    private String testUsername;
    private String testEmail;

    @BeforeClass(alwaysRun = true)
    public void setup() {
        baseUrl = System.getProperty("baseUrl", "http://localhost:8080/QuanLyAmNhac");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));

        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        long ts = System.currentTimeMillis();
        testUsername = "sel_" + ts;
        testEmail = "sel_" + ts + "@example.com";
    }

    @AfterMethod(alwaysRun = true)
    public void logResult(ITestResult result) {
        if (result.getStatus() == ITestResult.SUCCESS) {
            System.out.println("[PASS] " + result.getMethod().getMethodName());
        } else if (result.getStatus() == ITestResult.FAILURE) {
            System.out.println("[FAIL] " + result.getMethod().getMethodName());
        }
    }

    @AfterClass(alwaysRun = true)
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(priority = 1, groups = {"smoke", "ui"})
    public void testRegisterSuccess() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(baseUrl);
        registerPage.register(testUsername, "123456", "Selenium User", testEmail);

        wait.until(ExpectedConditions.urlContains("/login"));
        assertTrue(driver.getCurrentUrl().contains("/login"), "Đăng ký xong phải chuyển về /login");
    }

    @Test(priority = 2, groups = {"smoke", "ui"}, dependsOnMethods = "testRegisterSuccess")
    public void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);
        loginPage.login(testUsername, "123456");

        wait.until(ExpectedConditions.urlContains("/home"));
        assertTrue(driver.getCurrentUrl().contains("/home"), "Đăng nhập thành công phải vào /home");
    }

    @Test(priority = 3, groups = {"ui"})
    public void testLoginFailWrongPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);
        loginPage.login(testUsername, "sai_mat_khau");

        assertEquals(loginPage.getErrorMessage(), "Sai tài khoản hoặc mật khẩu!");
    }

    @Test(priority = 4, groups = {"smoke", "ui"})
    public void testAdminCrudUser() {
        String adminUser = System.getProperty("adminUser", "admin");
        String adminPass = System.getProperty("adminPass", "123");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);
        loginPage.login(adminUser, adminPass);
        wait.until(ExpectedConditions.urlContains("/home"));

        UserCrudPage crudPage = new UserCrudPage(driver);
        crudPage.open(baseUrl);

        String crudUsername = "crud_" + System.currentTimeMillis();
        String crudEmail = crudUsername + "@example.com";

        // CREATE + READ
        crudPage.saveUser(crudUsername, "123456", "CRUD Test", crudEmail, "USER");
        assertTrue(crudPage.containsUser(crudUsername), "User mới tạo phải xuất hiện trong bảng");

        // UPDATE
        crudPage.clickEditForUser(crudUsername);
        crudPage.saveUser(crudUsername, "123456", "CRUD Updated", crudEmail, "USER");
        assertTrue(crudPage.containsUser("CRUD Updated"), "Tên user sau khi cập nhật phải hiển thị");

        // DELETE
        crudPage.deleteUser(crudUsername);
        assertFalse(crudPage.containsUser(crudUsername), "User sau khi xóa không còn trong bảng");
    }
}
