package pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class UserCrudPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By toggleFormBtn = By.id("toggleFormBtn");
    private final By usernameField = By.id("f-username");
    private final By passwordField = By.id("f-password");
    private final By fullnameField = By.id("f-fullname");
    private final By emailField = By.id("f-email");
    private final By roleSelect = By.id("f-role");
    private final By saveBtn = By.cssSelector("button.btn-save");
    private final By usersTable = By.cssSelector(".users-table");

    public UserCrudPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/users");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usersTable));
    }

    public void saveUser(String username, String password, String fullname, String email, String role) {
        if (!driver.findElement(usernameField).isDisplayed()) {
            driver.findElement(toggleFormBtn).click();
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
        driver.findElement(usernameField).clear();
        driver.findElement(usernameField).sendKeys(username);
        driver.findElement(passwordField).clear();
        driver.findElement(passwordField).sendKeys(password);
        driver.findElement(fullnameField).clear();
        driver.findElement(fullnameField).sendKeys(fullname);
        driver.findElement(emailField).clear();
        driver.findElement(emailField).sendKeys(email);
        new Select(driver.findElement(roleSelect)).selectByValue(role);
        WebElement saveButton = driver.findElement(saveBtn);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'}); arguments[0].click();", saveButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(usersTable));
    }

    public boolean containsUser(String username) {
        return driver.findElement(usersTable).getText().contains(username);
    }

    public void clickEditForUser(String username) {
        List<WebElement> rows = driver.findElements(By.cssSelector(".users-table tbody tr"));
        for (WebElement row : rows) {
            if (row.getText().contains(username)) {
                WebElement editLink = row.findElement(By.cssSelector("a[href*='action=edit']"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'}); arguments[0].click();", editLink);
                if (!driver.findElement(usernameField).isDisplayed()) {
                    driver.findElement(toggleFormBtn).click();
                }
                wait.until(ExpectedConditions.visibilityOfElementLocated(usernameField));
                return;
            }
        }
        throw new IllegalStateException("Không tìm thấy user để sửa: " + username);
    }

    public void deleteUser(String username) {
        List<WebElement> rows = driver.findElements(By.cssSelector(".users-table tbody tr"));
        for (WebElement row : rows) {
            if (row.getText().contains(username)) {
                WebElement deleteBtn = row.findElement(By.cssSelector("form button[type='submit']"));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'}); arguments[0].click();", deleteBtn);
                wait.until(ExpectedConditions.alertIsPresent());
                driver.switchTo().alert().accept();
                wait.until(ExpectedConditions.visibilityOfElementLocated(usersTable));
                return;
            }
        }
        throw new IllegalStateException("Không tìm thấy user để xóa: " + username);
    }
}
