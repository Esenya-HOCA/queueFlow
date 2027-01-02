package com.queueflow.booking;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class IsletmeTakvimiE2E {
    @LocalServerPort int port;
    WebDriver browser;
    WebDriverWait wait;
    @BeforeEach void baslat() {
        var options = new ChromeOptions();
        options.addArguments("--headless=new","--disable-dev-shm-usage");
        if (Boolean.getBoolean("qf.chrome.noSandbox")) options.addArguments("--no-sandbox");
        browser = new ChromeDriver(options);
        wait = new WebDriverWait(browser,Duration.ofSeconds(20));
        wait.ignoring(StaleElementReferenceException.class);
        LocalDate day = LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(7)
            .with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY));
        browser.get("http://localhost:"+port+"/business-calendar?gun="+day);
    }
    @AfterEach void bitir() { if (browser != null) browser.quit(); }
    @Test void isletmeSecimiHizmetleriDegistirir() {
        var businesses = new Select(browser.findElement(By.id("business")));
        assertTrue(businesses.getOptions().size() >= 2);
        businesses.selectByVisibleText("Kent Oto");
        browser.findElement(By.cssSelector("form[method=get] button")).click();
        wait.until(d -> new Select(d.findElement(By.id("service"))).getOptions().stream()
            .anyMatch(o -> o.getText().contains("Araç kontrolü")));
        assertEquals(1,new Select(browser.findElement(By.id("employee"))).getOptions().size());
    }
    @Test void randevuOlusturVeIptalEt() {
        var slots = new Select(browser.findElement(By.id("slot")));
        assertFalse(slots.getOptions().isEmpty());
        browser.findElement(By.id("book")).click();
        wait.until(d -> d.findElement(By.cssSelector("[role=status]")).getText().contains("oluşturuldu"));
        var confirmed = browser.findElements(By.cssSelector("article[data-status=CONFIRMED]"));
        assertFalse(confirmed.isEmpty());
        String id = confirmed.get(0).getAttribute("data-id");
        browser.findElement(By.cssSelector("article[data-id='"+id+"'] button[value=CANCELLED]")).click();
        wait.until(d -> d.findElement(By.cssSelector("article[data-id='"+id+"']")).getAttribute("data-status").equals("CANCELLED"));
    }
    @Test void randevuSaatiDegistirilir() {
        String day = browser.findElement(By.id("day")).getAttribute("value");
        String original = new Select(browser.findElement(By.id("slot"))).getFirstSelectedOption().getAttribute("value");
        browser.findElement(By.id("book")).click();
        wait.until(d -> d.findElement(By.cssSelector("[role=status]")).getText().contains("oluşturuldu"));
        var booking = browser.findElement(By.cssSelector("article[data-status=CONFIRMED]"));
        String id = booking.getAttribute("data-id");
        booking.findElement(By.tagName("a")).click();
        browser.get("http://localhost:"+port+"/business-calendar?tasima="+id+"&tasimaGun="+day);
        var options = new Select(browser.findElement(By.id("move-slot")));
        assertFalse(options.getOptions().isEmpty());
        String next = options.getFirstSelectedOption().getAttribute("value");
        assertNotEquals(original,next);
        browser.findElement(By.cssSelector("form:has(#move-slot) button")).click();
        wait.until(d -> d.findElement(By.cssSelector("[role=status]")).getText().contains("yeniden planlandı"));
        browser.findElement(By.cssSelector("article[data-id='"+id+"'] button[value=CANCELLED]")).click();
        wait.until(d -> d.findElement(By.cssSelector("article[data-id='"+id+"']")).getAttribute("data-status").equals("CANCELLED"));
    }
}
