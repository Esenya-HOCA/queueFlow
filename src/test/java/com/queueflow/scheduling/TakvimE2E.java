package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TakvimE2E {
    @LocalServerPort int port;
    @Test void tarayicidanRandevuOlusturulurVeIptalEdilir() {
        var options = new ChromeOptions();
        options.addArguments("--headless=new", "--disable-dev-shm-usage");
        WebDriver browser = new ChromeDriver(options);
        try {
            var wait = new WebDriverWait(browser, Duration.ofSeconds(15));
            browser.get("http://127.0.0.1:" + port + "/calendar");
            assertEquals("QueueFlow", browser.findElement(By.tagName("h1")).getText());
            int before = browser.findElements(By.cssSelector("button.cancel")).size();
            browser.findElement(By.id("book")).click();
            wait.until(d -> d.findElement(By.cssSelector("[role=status]")).getText().contains("oluşturuldu"));
            assertEquals(before + 1, browser.findElements(By.cssSelector("button.cancel")).size());
            browser.findElements(By.cssSelector("button.cancel")).get(0).click();
            wait.until(d -> d.findElement(By.cssSelector("[role=status]")).getText().contains("iptal edildi"));
            assertEquals(before, browser.findElements(By.cssSelector("button.cancel")).size());
        } finally { browser.quit(); }
    }
}
