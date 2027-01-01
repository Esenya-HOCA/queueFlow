package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TakvimControllerTest {
    private int durum;
    private final UUID id = UUID.randomUUID();
    private final Instant start = Instant.parse("2030-01-07T06:00:00Z");
    private final DemoTakvim calendar = new DemoTakvim(null, Clock.systemUTC()) {
        @Override public List<Instant> oneriler() { return List.of(start); }
        @Override public List<Kayit> listele() { return List.of(new Kayit(id,start,start.plusSeconds(1800),"CONFIRMED")); }
        @Override public UUID ayirt(Instant time) {
            if (durum == 1) throw new IllegalArgumentException();
            if (durum == 2) throw new DataIntegrityViolationException("Çakışma");
            return id;
        }
        @Override public void iptal(UUID booking) {
            if (durum == 1) throw new IllegalArgumentException();
        }
    };
    @Test void randevuGorunumuKimligiVeBaslangiciKorur() {
        var model = new ExtendedModelMap();
        assertEquals("calendar", new TakvimController(calendar).takvim(model));
        assertEquals(List.of(new TakvimController.Gorunum(id,"07.01.2030 09:00","CONFIRMED",start)),model.get("kayitlar"));
        assertEquals(List.of(new TakvimController.Secenek(start.toString(),"07.01.2030 09:00")),model.get("oneriler"));
    }
    @Test void randevuOlusturmaSonuclari() {
        var controller = new TakvimController(calendar);
        var redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/calendar",controller.ayir(start.toString(),redirect));
        assertEquals("Randevu oluşturuldu.",redirect.getFlashAttributes().get("mesaj"));
        controller.ayir("gecersiz",redirect);
        assertTrue(redirect.getFlashAttributes().get("mesaj").toString().contains("oluşturulamadı"));
        durum=1;
        controller.ayir(start.toString(),redirect);
        assertTrue(redirect.getFlashAttributes().get("mesaj").toString().contains("oluşturulamadı"));
        durum=2;
        controller.ayir(start.toString(),redirect);
        assertEquals("Bu saat artık dolu.",redirect.getFlashAttributes().get("mesaj"));
    }
    @Test void iptalSonuclari() {
        var controller = new TakvimController(calendar);
        var redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/calendar",controller.iptal(id,redirect));
        assertEquals("Randevu iptal edildi.",redirect.getFlashAttributes().get("mesaj"));
        durum=1;
        controller.iptal(id,redirect);
        assertEquals("Randevu bulunamadı.",redirect.getFlashAttributes().get("mesaj"));
    }
}
