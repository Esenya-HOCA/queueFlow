package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class IsletmeSayfasiIT {
    @LocalServerPort int port;
    @Test void isletmeSayfasiHizmetVeCalisanlariGosterir() throws Exception {
        var response = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create("http://localhost:"+port+"/business-calendar")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
        assertEquals(200,response.statusCode(),"İşletme sayfası görüntülenemedi.");
        assertTrue(response.body().contains("id=\"business\""),"İşletme seçimi görünmüyor.");
        assertTrue(response.body().contains("id=\"service\""),"Hizmet seçimi görünmüyor.");
        assertTrue(response.body().contains("id=\"employee\""),"Çalışan seçimi görünmüyor.");
    }
}
