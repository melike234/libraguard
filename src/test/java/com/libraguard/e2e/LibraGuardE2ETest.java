package com.libraguard.e2e;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LibraGuardE2ETest {

    @LocalServerPort
    private int port;

    private WebDriver driver;
    private WebDriverWait wait;

    @RegisterExtension
    TestWatcher screenshotWatcher = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            captureScreenshot(context.getDisplayName());
            quitDriver();
        }

        @Override
        public void testSuccessful(ExtensionContext context) {
            quitDriver();
        }

        @Override
        public void testAborted(ExtensionContext context, Throwable cause) {
            quitDriver();
        }
    };

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage", "--window-size=1440,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    private void quitDriver() {
        if (driver != null) {
            driver.quit();
            driver = null;
        }
    }

    private void loginAsAdmin() {
        driver.get(baseUrl() + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("admin");
        driver.findElement(By.id("password")).sendKeys("libraguard");
        driver.findElement(By.cssSelector("button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/dashboard"));
    }

    private void captureScreenshot(String testName) {
        if (driver instanceof TakesScreenshot ts) {
            try {
                Path dir = Path.of("target", "e2e-screenshots");
                Files.createDirectories(dir);
                String safeName = testName.replaceAll("[^a-zA-Z0-9._-]", "_");
                Path source = ts.getScreenshotAs(OutputType.FILE).toPath();
                Files.copy(source, dir.resolve(safeName + ".png"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
            }
        }
    }

    @Test
    void loginRejectsInvalidCredentialsAndAcceptsValidLogin(TestInfo info) {
        driver.get(baseUrl() + "/login");
        driver.findElement(By.id("username")).sendKeys("wrong");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement errorAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-error")));
        assertThat(errorAlert.getText()).contains("hatalı");

        loginAsAdmin();
        assertThat(driver.getPageSource()).contains("Ana Sayfa");
    }

    @Test
    void userCanAddBookMemberBorrowAndReturnThroughBrowser() {
        loginAsAdmin();

        // 1. Kitap ekle
        driver.get(baseUrl() + "/books");
        driver.findElement(By.id("title")).sendKeys("Selenium E2E Kitabi");
        driver.findElement(By.id("author")).sendKeys("Test Yazar");
        driver.findElement(By.id("isbn")).sendKeys("9789998887776");
        driver.findElement(By.id("category")).sendKeys("Test");
        WebElement copies = driver.findElement(By.id("totalCopies"));
        copies.clear();
        copies.sendKeys("2");
        driver.findElement(By.cssSelector("form[action$='/books'] button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("Selenium E2E Kitabi");

        // 2. Uye ekle
        driver.get(baseUrl() + "/members");
        driver.findElement(By.id("fullName")).sendKeys("E2E Kullanici");
        driver.findElement(By.id("email")).sendKeys("e2e.user@libraguard.test");
        driver.findElement(By.cssSelector("form[action$='/members'] button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("E2E Kullanici");

        // 3. Odunc ver
        driver.get(baseUrl() + "/loans");
        Select bookSelect = new Select(driver.findElement(By.id("bookId")));
        bookSelect.getOptions().stream()
                .filter(opt -> opt.getText().contains("Selenium E2E Kitabi"))
                .findFirst()
                .orElseThrow()
                .click();
        Select memberSelect = new Select(driver.findElement(By.id("memberId")));
        memberSelect.getOptions().stream()
                .filter(opt -> opt.getText().contains("E2E Kullanici"))
                .findFirst()
                .orElseThrow()
                .click();
        driver.findElement(By.cssSelector("form[action$='/loans/borrow'] button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("Ödünç verildi");

        // 4. Tek tikla iade al
        driver.findElement(By.cssSelector("form[action$='/return'] button[type='submit']")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("İade Edildi");
    }
}
