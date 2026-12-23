package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TakvimE2E {
    @LocalServerPort int port;

    @Test void tarayicidanRandevuOlusturulurVeIptalEdilir() {
        var options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-dev-shm-usage");
        options.setPageLoadStrategy(PageLoadStrategy.EAGER);
        WebDriver browser = new ChromeDriver(options);
        try {
            browser.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(25));
            var wait = new WebDriverWait(browser, Duration.ofSeconds(15));
            String adres = "http://127.0.0.1:" + port + "/calendar";
            browser.get(adres);
            wait.until(d -> !d.findElements(By.id("slot")).isEmpty());
            assertEquals("QueueFlow", browser.findElement(By.tagName("h1")).getText());
            String secilenSaat = new Select(browser.findElement(By.id("slot"))).getFirstSelectedOption().getText();
            int oncekiSayi = browser.findElements(By.cssSelector("button.cancel")).size();
            browser.findElement(By.id("book")).click();
            wait.until(d -> d.findElements(By.cssSelector("[role=status]")).stream()
                .anyMatch(e -> e.getText().contains("oluşturuldu")));
            assertEquals(oncekiSayi + 1, browser.findElements(By.cssSelector("button.cancel")).size());
            WebElement satir = browser.findElements(By.cssSelector("#bookings li")).stream()
                .filter(e -> e.getText().contains(secilenSaat) && e.getText().contains("CONFIRMED"))
                .findFirst().orElseThrow();
            satir.findElement(By.cssSelector("button.cancel")).click();
            wait.until(d -> d.findElements(By.cssSelector("[role=status]")).stream()
                .anyMatch(e -> e.getText().contains("iptal edildi")));
            assertEquals(oncekiSayi, browser.findElements(By.cssSelector("button.cancel")).size());
        } catch (RuntimeException | AssertionError hata) {
            try {
                Files.createDirectories(Path.of("target"));
                Files.write(Path.of("target/e2e-hata.png"), ((TakesScreenshot) browser).getScreenshotAs(OutputType.BYTES));
                System.err.println("E2E sayfası: " + browser.getCurrentUrl() + " / " + browser.getTitle());
            } catch (Exception goruntuHatasi) {
                System.err.println("E2E ekran görüntüsü alınamadı.");
            }
            throw hata;
        } finally {
            browser.quit();
        }
    }
}