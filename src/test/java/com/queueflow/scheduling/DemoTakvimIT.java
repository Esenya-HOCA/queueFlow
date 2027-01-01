package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoTakvimIT {
    @Autowired DemoTakvim calendar;
    @Test void randevuKaydedilirVeIptalEdilinceSaatBosalir() {
        var slot = calendar.oneriler().get(0);
        var id = calendar.ayirt(slot);
        try {
            assertTrue(calendar.listele().stream().anyMatch(k -> k.id().equals(id) && k.durum().equals("CONFIRMED")));
            assertThrows(IllegalArgumentException.class, () -> calendar.ayirt(slot));
        } finally { calendar.iptal(id); }
        assertTrue(calendar.oneriler().contains(slot));
    }
    @Test void eszamanliRandevulardanYalnizcaBiriOlusturulur() throws Exception {
        var slot = calendar.oneriler().get(0);
        var pool = Executors.newFixedThreadPool(2);
        var ready = new CountDownLatch(1);
        Callable<java.util.UUID> task = () -> {
            ready.await();
            try { return calendar.ayirt(slot); }
            catch (RuntimeException expectedConflict) { return null; }
        };
        try {
            var a = pool.submit(task); var b = pool.submit(task); ready.countDown();
            var first = a.get(20, TimeUnit.SECONDS); var second = b.get(20, TimeUnit.SECONDS);
            try { assertTrue((first == null) != (second == null)); }
            finally {
                if (first != null) calendar.iptal(first);
                if (second != null) calendar.iptal(second);
            }
        } finally { pool.shutdownNow(); }
    }
    @Test void olmayanVeyaIptalEdilmisKayitTekrarIptalEdilemez() {
        assertThrows(IllegalArgumentException.class,() -> calendar.iptal(java.util.UUID.randomUUID()));
        var slot = calendar.oneriler().get(0);
        var id = calendar.ayirt(slot);
        calendar.iptal(id);
        assertThrows(IllegalArgumentException.class,() -> calendar.iptal(id));
        assertTrue(calendar.oneriler().contains(slot));
    }
}
