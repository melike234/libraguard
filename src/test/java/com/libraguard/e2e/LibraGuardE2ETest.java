package com.libraguard.e2e;

import com.libraguard.model.AppUser;
import com.libraguard.model.Book;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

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

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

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
        if (!userRepository.existsByUsernameIgnoreCase("admin")) {
            String hash = passwordEncoder.encode("libraguard");
            userRepository.save(new AppUser("admin", "Admin", "admin@e2e.local", hash, Role.ADMIN));
            userRepository.save(new AppUser("librarian", "Librarian", "lib@e2e.local", hash, Role.LIBRARIAN));
            userRepository.save(new AppUser("member", "Member", "mem@e2e.local", hash, Role.MEMBER));
        }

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

    private void loginAs(String username, String password) {
        driver.get(baseUrl() + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys(username);
        driver.findElement(By.id("password")).sendKeys(password);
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

    // Test: Tarayıcıda yanlış girişte hata uyarısı çıktığını ve doğru admin girişinin açıldığını test eder.
    @Test
    void loginRejectsInvalidCredentialsAndAcceptsValidAdminLogin() {
        driver.get(baseUrl() + "/login");
        driver.findElement(By.id("username")).sendKeys("wrong");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        WebElement errorAlert = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-error")));
        assertThat(errorAlert.getText()).contains("hatalı");

        loginAs("admin", "libraguard");
        assertThat(driver.getPageSource()).contains("Ana Sayfa");
    }

    // Test: Tarayıcıda yeni üye kaydı yapıp MEMBER rolüyle giriş yapılabildiğini test eder.
    @Test
    void userCanRegisterAndSignInAsMember() {
        String uniq = String.valueOf(System.currentTimeMillis()).substring(7);
        driver.get(baseUrl() + "/register");
        driver.findElement(By.id("username")).sendKeys("e2ereg" + uniq);
        driver.findElement(By.id("fullName")).sendKeys("Kayitli E2E");
        driver.findElement(By.id("email")).sendKeys("e2ereg" + uniq + "@test.local");
        driver.findElement(By.id("password")).sendKeys("secret123");
        driver.findElement(By.cssSelector("button[type='submit']")).click();

        wait.until(ExpectedConditions.urlContains("/login"));
        loginAs("e2ereg" + uniq, "secret123");
        assertThat(driver.getPageSource()).contains("MEMBER");
    }

    // Test: Tarayıcıda MEMBER'ın kendi sayfalarını açıp yönetim sayfalarında 403 gördüğünü test eder.
    @Test
    void memberRoleCanViewBooksAndMyLoansButGets403OnAdminAndMembers() {
        loginAs("member", "libraguard");

        driver.get(baseUrl() + "/books");
        assertThat(driver.getPageSource()).contains("Kitaplar");

        driver.get(baseUrl() + "/my-loans");
        assertThat(driver.getPageSource()).contains("Ödünçlerim");

        driver.get(baseUrl() + "/members");
        assertThat(driver.getPageSource()).contains("403");

        driver.get(baseUrl() + "/admin/users");
        assertThat(driver.getPageSource()).contains("403");
    }

    // Test: Tarayıcıda LIBRARIAN'ın operasyon ekranlarını açıp admin raporunda 403 gördüğünü test eder.
    @Test
    void librarianCanOpenOperationsButGets403OnAdminPages() {
        loginAs("librarian", "libraguard");

        driver.get(baseUrl() + "/books");
        assertThat(driver.getPageSource()).contains("Yeni Kitap Ekle");

        driver.get(baseUrl() + "/members");
        assertThat(driver.getPageSource()).contains("Yeni Üye Ekle");

        driver.get(baseUrl() + "/loans/overdue");
        assertThat(driver.getPageSource()).contains("Gecikmiş Kitaplar");

        driver.get(baseUrl() + "/admin/reports");
        assertThat(driver.getPageSource()).contains("403");
    }

    // Test: Tarayıcıda ADMIN'in kullanıcılar, raporlar ve profil sayfalarını açabildiğini test eder.
    @Test
    void adminCanViewUsersAndReportsAndProfilePages() {
        loginAs("admin", "libraguard");

        driver.get(baseUrl() + "/admin/users");
        assertThat(driver.getPageSource()).contains("Kullanıcı");

        driver.get(baseUrl() + "/admin/reports");
        assertThat(driver.getPageSource()).contains("Yönetim Raporları");

        driver.get(baseUrl() + "/profile");
        assertThat(driver.getPageSource()).contains("Şifre Değiştir");
    }

    // Test: Tarayıcıda kitap ekle → üye ekle → ödünç ver → tek tıkla iade al akışını test eder.
    @Test
    void userCanAddBookMemberBorrowAndReturnThroughBrowser() {
        String uniq = String.valueOf(System.currentTimeMillis()).substring(7);
        String isbn = ("978888" + uniq + "1").substring(0, 13);
        loginAs("admin", "libraguard");

        // 1. Kitap ekle ve detayina git
        driver.get(baseUrl() + "/books");
        driver.findElement(By.id("title")).sendKeys("Selenium E2E Kitabi " + uniq);
        driver.findElement(By.id("author")).sendKeys("Test Yazar");
        driver.findElement(By.id("isbn")).sendKeys(isbn);
        new Select(driver.findElement(By.id("category"))).selectByValue("Yazılım");
        WebElement copies = driver.findElement(By.id("totalCopies"));
        copies.clear();
        copies.sendKeys("2");
        driver.findElement(By.cssSelector("form[action$='/books'] button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("Selenium E2E Kitabi " + uniq);

        // 2. Uye ekle
        driver.get(baseUrl() + "/members");
        driver.findElement(By.id("fullName")).sendKeys("E2E Kullanici " + uniq);
        driver.findElement(By.id("email")).sendKeys("e2e." + uniq + "@libraguard.test");
        driver.findElement(By.cssSelector("form[action$='/members'] button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("E2E Kullanici " + uniq);

        // 3. Odunc ver
        driver.get(baseUrl() + "/loans");
        Select bookSelect = new Select(driver.findElement(By.id("bookId")));
        bookSelect.getOptions().stream()
                .filter(opt -> opt.getText().contains("Selenium E2E Kitabi " + uniq))
                .findFirst()
                .orElseThrow()
                .click();
        Select memberSelect = new Select(driver.findElement(By.id("memberId")));
        memberSelect.getOptions().stream()
                .filter(opt -> opt.getText().contains("E2E Kullanici " + uniq))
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

    // Test: Tarayıcıda Çıkış Yap butonunun /login?logout ekranına döndürdüğünü test eder.
    @Test
    void logoutRedirectsToLoginPage() {
        loginAs("admin", "libraguard");
        driver.findElement(By.cssSelector("form[action$='/logout'] button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/login?logout"));
        assertThat(driver.getPageSource()).contains("Çıkış yapıldı");
    }

    // Test: Tarayıcıda üyenin şikayet gönderip ADMIN'in yanıtlayabildiğini test eder.
    @Test
    void memberFeedbackCanBeSubmittedAndAnsweredByAdminInBrowser() {
        String uniq = String.valueOf(System.currentTimeMillis()).substring(7);
        String subject = "E2E Sikayet " + uniq;

        // 1. Uye sikayet gonderir
        loginAs("member", "libraguard");
        driver.get(baseUrl() + "/feedback");
        new Select(driver.findElement(By.id("type"))).selectByValue("COMPLAINT");
        driver.findElement(By.id("subject")).sendKeys(subject);
        driver.findElement(By.id("message")).sendKeys("Selenium uzerinden gonderilen test sikayeti.");
        driver.findElement(By.cssSelector("form.feedback-form button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains(subject);

        // 2. Uye cikis yapar, Admin giris yapip yanitlar
        driver.findElement(By.cssSelector("form[action$='/logout'] button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/login"));

        loginAs("admin", "libraguard");
        driver.get(baseUrl() + "/admin/feedback?tab=complaints");
        assertThat(driver.getPageSource()).contains(subject);

        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("details.fb-card summary.fb-card-summary"))).click();
        WebElement replyInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("details.fb-card[open] input.respond-input")));
        replyInput.clear();
        replyInput.sendKeys("Admin E2E yaniti " + uniq);
        driver.findElement(By.cssSelector("details.fb-card[open] form.fb-reply-form button[type='submit']")).click();

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success")));
        assertThat(driver.getPageSource()).contains("Admin E2E yaniti " + uniq);
    }

    // Test: Sol menü daraltma, Geri butonu ve Kart/Liste görünüm geçiş butonlarını test eder.
    @Test
    void sidebarCollapseBackButtonAndBooksViewToggleWorkActively() {
        if (bookRepository.count() == 0) {
            bookRepository.save(new Book("E2E Gorunum Kitabi", "Test Yazar", "9780132350884", "Yazılım", 3, 3));
        }
        loginAs("admin", "libraguard");

        // 1. Sol menu daraltma butonu calisir
        WebElement sidebar = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("appSidebar")));
        assertThat(sidebar.getAttribute("class")).doesNotContain("collapsed");
        driver.findElement(By.cssSelector(".sidebar-toggle")).click();
        assertThat(sidebar.getAttribute("class")).contains("collapsed");

        // 2. Kitaplar sayfasinda Kart / Liste gorunum gecisi ve Geri butonu calisir
        driver.get(baseUrl() + "/books");
        WebElement backBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".back-btn")));
        assertThat(backBtn.isDisplayed()).isTrue();

        driver.findElement(By.id("btnListView")).click();
        assertThat(driver.findElement(By.id("booksListView")).isDisplayed()).isTrue();

        driver.findElement(By.id("btnGridView")).click();
        assertThat(driver.findElement(By.id("booksGridView")).isDisplayed()).isTrue();
    }
}
