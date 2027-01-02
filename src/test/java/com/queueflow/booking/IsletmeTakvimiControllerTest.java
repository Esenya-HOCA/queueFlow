package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class IsletmeTakvimiControllerTest {
    private final UUID business = UUID.randomUUID(), service = UUID.randomUUID(), employee = UUID.randomUUID(), booking = UUID.randomUUID();
    private final Instant start = Instant.parse("2030-01-07T06:00:00Z");
    private boolean empty, fail;
    private LocalDate firstAvailable;
    private final RandevuIslemleri fake = new RandevuIslemleri(null,Clock.systemUTC()) {
        @Override public List<Isletme> isletmeler() { return empty ? List.of() : List.of(new Isletme(business,"Studio","İstanbul","Europe/Istanbul")); }
        @Override public List<Hizmet> hizmetler(UUID id) { return List.of(new Hizmet(service,"Kesim",30,BigDecimal.TEN,"TRY")); }
        @Override public List<Calisan> calisanlar(UUID id) { return List.of(new Calisan(employee,"Ada")); }
        @Override public List<Instant> musait(UUID s, UUID e, LocalDate d) {
            return firstAvailable != null && d.isBefore(firstAvailable) ? List.of() : List.of(start);
        }
        @Override public List<Instant> yenidenPlanlamaSaatleri(UUID c, UUID id, LocalDate d) { return List.of(start); }
        @Override public List<Randevu> listele(UUID c) { return List.of(new Randevu(booking,"Studio","Kesim","Ada",start,start.plusSeconds(1800),"CONFIRMED","Europe/Istanbul")); }
        @Override public UUID olustur(UUID c, UUID s, UUID e, Instant t, String note) { if (fail) throw new IllegalArgumentException(); return booking; }
        @Override public void degistir(UUID c, UUID id, String status) { if (fail) throw new IllegalArgumentException("Geçersiz durum."); }
        @Override public void degerlendir(UUID c, UUID id, int rating, String comment) { if (fail) throw new IllegalArgumentException("Geçersiz puan."); }
        @Override public void yenidenPlanla(UUID c, UUID id, Instant t) { if (fail) throw new IllegalArgumentException(); }
    };
    private final IsletmeTakvimiController controller = new IsletmeTakvimiController(fake,Clock.fixed(start,ZoneOffset.UTC));
    @Test void secimlerVeTasimaSaatleriGorunumeAktarilir() {
        var model = new ExtendedModelMap();
        assertEquals("business-calendar",controller.ekran(business,service,employee,LocalDate.of(2030,1,7),booking,null,model));
        assertEquals(List.of(new IsletmeTakvimiController.Saat(start.toString(),"09:00")),model.get("saatler"));
        assertEquals(List.of(start),model.get("tasimaSaatleri"));
        assertEquals(1,((List<?>)model.get("kayitlar")).size());
    }
    @Test void bosKatalogGosterilir() {
        empty=true;
        var model = new ExtendedModelMap();
        assertEquals("business-calendar",controller.ekran(null,null,null,null,null,null,model));
        assertEquals(List.of(),model.get("isletmeler"));
    }
    @Test void ilkAcilistaUygunGunSecilirAmaKullaniciTarihiKorunur() {
        firstAvailable = LocalDate.of(2030,1,10);
        var model = new ExtendedModelMap();
        controller.ekran(null,null,null,null,null,null,model);
        assertEquals(firstAvailable,model.get("gun"));
        assertFalse(((List<?>)model.get("saatler")).isEmpty());
        var selected = LocalDate.of(2030,1,8);
        controller.ekran(null,null,null,selected,null,null,model);
        assertEquals(selected,model.get("gun"));
        assertEquals(List.of(),model.get("saatler"));
    }
    @Test void randevuVeDurumMesajlari() {
        var redirect = new RedirectAttributesModelMap();
        assertEquals("redirect:/business-calendar",controller.ayir(service,employee,start.toString(),null,redirect));
        assertEquals("Randevu oluşturuldu.",redirect.getFlashAttributes().get("mesaj"));
        fail=true;
        controller.ayir(service,employee,start.toString(),null,redirect);
        assertTrue(redirect.getFlashAttributes().get("mesaj").toString().contains("oluşturulamadı"));
        controller.durum(booking,"CANCELLED",redirect);
        assertEquals("Geçersiz durum.",redirect.getFlashAttributes().get("mesaj"));
        controller.yorum(booking,0,null,redirect);
        assertEquals("Geçersiz puan.",redirect.getFlashAttributes().get("mesaj"));
        controller.yeniden(booking,start.toString(),redirect);
        assertEquals("Randevu yeniden planlanamadı.",redirect.getFlashAttributes().get("mesaj"));
    }
    @Test void gecersizZamanMetniReddedilir() {
        var redirect = new RedirectAttributesModelMap();
        controller.ayir(service,employee,"invalid",null,redirect);
        assertTrue(redirect.getFlashAttributes().get("mesaj").toString().contains("oluşturulamadı"));
        controller.yeniden(booking,"invalid",redirect);
        assertEquals("Randevu yeniden planlanamadı.",redirect.getFlashAttributes().get("mesaj"));
    }
    @Test void durumDegerlendirmeVeTasimaBasariliMesajlari() {
        var redirect = new RedirectAttributesModelMap();
        controller.durum(booking,"CANCELLED",redirect);
        assertEquals("Randevu güncellendi.",redirect.getFlashAttributes().get("mesaj"));
        controller.yorum(booking,5,"İyi",redirect);
        assertEquals("Değerlendirme kaydedildi.",redirect.getFlashAttributes().get("mesaj"));
        controller.yeniden(booking,start.toString(),redirect);
        assertEquals("Randevu yeniden planlandı.",redirect.getFlashAttributes().get("mesaj"));
    }
    @Test void bilinmeyenSecimlerdeIlkKayitKullanilir() {
        var model = new ExtendedModelMap();
        controller.ekran(UUID.randomUUID(),UUID.randomUUID(),UUID.randomUUID(),null,null,null,model);
        assertEquals(business,((RandevuIslemleri.Isletme)model.get("isletme")).id());
        assertEquals(service,((RandevuIslemleri.Hizmet)model.get("hizmet")).id());
        assertEquals(employee,((RandevuIslemleri.Calisan)model.get("calisan")).id());
    }
}
