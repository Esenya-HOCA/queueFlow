package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.nio.file.*;
import java.time.Duration;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TakvimE2E {
    @LocalServerPort int port;
    @Autowired DemoTakvim takvim;

    @Test void tarayicidanRandevuOlusturulurVeIptalEdilir() {
        var options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-dev-shm-usage");
        if (Boolean.getBoolean("qf.chrome.noSandbox")) options.addArguments("--no-sandbox");
        WebDriver browser = new ChromeDriver(options);
        UUID olusturulanId = null;
        try {
            browser.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
            var wait = new WebDriverWait(browser, Duration.ofSeconds(15));
            wait.ignoring(StaleElementReferenceException.class);
            browser.get("http://127.0.0.1:" + port + "/calendar");
            wait.withMessage("Takvim formu açılmadı.")
                .until(d -> !d.findElements(By.id("slot")).isEmpty());
            assertEquals("QueueFlow", browser.findElement(By.tagName("h1")).getText());
            var secenekler = new Select(browser.findElement(By.id("slot")));
            assertFalse(secenekler.getOptions().isEmpty(), "Test için uygun saat bulunamadı.");
            String baslangic = secenekler.getFirstSelectedOption().getAttribute("value");
            browser.findElement(By.id("book")).click();
            wait.withMessage("Randevu oluşturma onayı alınamadı.")
                .until(d -> d.findElements(By.cssSelector("[role=status]")).stream()
                    .anyMatch(e -> e.getText().equals("Randevu oluşturuldu.")));
            By kayitKonumu = By.cssSelector("#bookings li[data-start='" + baslangic + "'][data-status='CONFIRMED']");
            WebElement kayit = wait.withMessage("Oluşturulan randevu listede bulunamadı.")
                .until(d -> d.findElement(kayitKonumu));
            olusturulanId = UUID.fromString(kayit.getAttribute("data-booking-id"));
            By kimlikKonumu = By.cssSelector("#bookings li[data-booking-id='" + olusturulanId + "']");
            kayit.findElement(By.cssSelector("button.cancel")).click();
            wait.withMessage("İptal onayı alınamadı.")
                .until(d -> d.findElements(By.cssSelector("[role=status]")).stream()
                    .anyMatch(e -> e.getText().equals("Randevu iptal edildi.")));
            WebElement iptalEdilen = wait.until(d -> d.findElement(kimlikKonumu));
            assertEquals("CANCELLED", iptalEdilen.getAttribute("data-status"));
            assertTrue(iptalEdilen.findElements(By.cssSelector("button.cancel")).isEmpty());
        } catch (RuntimeException | AssertionError hata) {
            try {
                Files.createDirectories(Path.of("target"));
                Files.write(Path.of("target/e2e-hata.png"), ((TakesScreenshot) browser).getScreenshotAs(OutputType.BYTES));
            } catch (Exception goruntuHatasi) {
                System.err.println("E2E ekran görüntüsü alınamadı.");
            }
            throw hata;
        } finally {
            try {
                browser.quit();
            } finally {
                if (olusturulanId != null) {
                    UUID kimlik = olusturulanId;
                    takvim.listele().stream()
                        .filter(k -> k.id().equals(kimlik) && k.durum().equals("CONFIRMED"))
                        .findFirst().ifPresent(k -> takvim.iptal(kimlik));
                }
            }
        }
    }
}