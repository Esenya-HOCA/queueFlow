package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PanelAkisTest {
    private final UUID business=UUID.fromString("20000000-0000-0000-0000-000000000001");
    private final UUID item=UUID.randomUUID();
    private final IsletmePaneliServisi panel=mock(IsletmePaneliServisi.class);
    private final MusteriIslemleri customers=mock(MusteriIslemleri.class);
    private final IsletmePaneliController workspace=new IsletmePaneliController(panel,customers,
        Clock.fixed(Instant.parse("2030-01-01T10:00:00Z"),ZoneOffset.UTC));
    private final RedirectAttributesModelMap flash=new RedirectAttributesModelMap();

    @Test void panelTarihVeBosKataloguIsler() {
        var model=new ExtendedModelMap();
        assertEquals("workspace",workspace.panel(null,null,"unknown",model));
        assertEquals("agenda",model.get("section"));
        var b=new IsletmePaneliServisi.Isletme(business,"Studio","Kategori","Adres","Europe/Istanbul");
        when(panel.isletmeler("")).thenReturn(List.of(b));
        when(panel.mesai(business)).thenReturn(List.of(new IsletmePaneliServisi.Mesai(1,"09:00","17:00",true)));
        assertEquals("workspace",workspace.panel(business,LocalDate.of(2030,1,2),"hours",model));
        assertEquals("hours",model.get("section"));
        assertEquals(7,((List<?>)model.get("hours")).size());
        assertEquals("explore",workspace.kesfet("Studio",model));
        assertEquals("notifications",workspace.bildirimler(model));
    }
    @Test void panelFormlariKaydederVeHatalariGosterir() {
        var b=new IsletmePaneliServisi.Isletme(business,"Studio","Kategori","Adres","Europe/Istanbul");
        when(panel.isletmeler("")).thenReturn(List.of(b));
        assertTrue(workspace.hizmet(business,"Kesim",30,BigDecimal.TEN,null,flash).contains("sekme=services"));
        workspace.hizmetDuzenle(item,business,"Kesim",40,BigDecimal.TEN,null,flash);
        verify(panel).hizmetKaydet(business,item,"Kesim",40,BigDecimal.TEN,null);
        workspace.hizmetDurum(item,business,false,flash);
        workspace.ekipDuzenle(item,business,"Uzman",true,flash);
        workspace.isletmeProfili(business,"Studio","Adres",null,null,flash);
        workspace.saat(business,1,LocalTime.of(9,0),LocalTime.of(17,0),true,flash);
        var start=LocalDateTime.of(2030,2,1,9,0);
        workspace.izin(business,item,start,start.plusHours(1),null,flash);
        workspace.izinKaldir(item,business,flash);
        workspace.tamamla(item,business,flash);
        verify(panel).tamamla(business,item);
        doThrow(new IllegalArgumentException("Geçersiz")).when(panel).hizmetDurumu(business,item,true);
        workspace.hizmetDurum(item,business,true,flash);
        assertEquals("Geçersiz",flash.getFlashAttributes().get("panelMesaj"));
        workspace.tamamla(item,UUID.randomUUID(),flash);
        assertTrue(flash.getFlashAttributes().get("panelMesaj").toString().contains("bulunamadı"));
    }
    @Test void musteriVeOperasyonFormlariSonucUretir() {
        var customer=new MusteriAlaniController(customers,mock(RandevuIslemleri.class));
        var operations=new YerelYonetimController(customers);
        var model=new ExtendedModelMap();
        assertEquals("profile",customer.profil(model));
        assertEquals("complaints",customer.sikayetler(model));
        assertEquals("history",customer.gecmis(item,model));
        assertEquals("operations",operations.ekran(model));
        customer.profilKaydet("Ada","Kaya",null,flash);
        customer.sikayetEkle("Konu","Açıklama",null,flash);
        customer.okundu(item,flash);
        operations.yanit(item,"RESOLVED","Yanıt",flash);
        operations.kategori(null,"Kategori",null,flash);
        verify(customers).sikayetYanitla(MusteriAlaniController.MUSTERI,item,"RESOLVED","Yanıt");
        doThrow(new IllegalArgumentException("Geçersiz")).when(customers).kategoriKaydet(null,"",null);
        operations.kategori(null,"",null,flash);
        assertEquals("Geçersiz",flash.getFlashAttributes().get("mesaj"));
    }
}
