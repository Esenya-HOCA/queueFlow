package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FormHataIslemeTest {
    private final MusteriIslemleri musteriler = mock(MusteriIslemleri.class);
    private final MusteriAlaniController musteri = new MusteriAlaniController(musteriler, mock(RandevuIslemleri.class));
    private final YerelYonetimController yonetim = new YerelYonetimController(musteriler);
    private final RedirectAttributesModelMap flash = new RedirectAttributesModelMap();
    private final UUID kisi = MusteriAlaniController.MUSTERI;
    private final UUID kayit = UUID.randomUUID();

    @Test void profilHatasiMesajaDonusturulur() {
        doThrow(new IllegalArgumentException("Ad gerekli.")).when(musteriler).profilKaydet(kisi,"","Kaya",null);
        assertEquals("redirect:/business-calendar/profile",musteri.profilKaydet("","Kaya",null,flash));
        assertEquals("Ad gerekli.",flash.getFlashAttributes().get("mesaj"));
    }

    @Test void sikayetHatasiMesajaDonusturulur() {
        doThrow(new IllegalArgumentException("Konu gerekli.")).when(musteriler).sikayetEkle(kisi,"","Açıklama",null);
        assertEquals("redirect:/business-calendar/complaints",musteri.sikayetEkle("","Açıklama",null,flash));
        assertEquals("Konu gerekli.",flash.getFlashAttributes().get("mesaj"));
    }

    @Test void bulunamayanBildirimMesajaDonusturulur() {
        doThrow(new IllegalArgumentException("Bildirim bulunamadı.")).when(musteriler).okundu(kisi,kayit);
        assertEquals("redirect:/business-calendar/notifications",musteri.okundu(kayit,flash));
        assertEquals("Bildirim bulunamadı.",flash.getFlashAttributes().get("mesaj"));
    }

    @Test void sikayetYanitHatasiMesajaDonusturulur() {
        doThrow(new IllegalArgumentException("Durum geçersiz.")).when(musteriler).sikayetYanitla(kisi,kayit,"INVALID","Yanıt");
        assertEquals("redirect:/business-calendar/operations",yonetim.yanit(kayit,"INVALID","Yanıt",flash));
        assertEquals("Durum geçersiz.",flash.getFlashAttributes().get("mesaj"));
    }
}
