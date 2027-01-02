package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class IsletmePaneliIT {
    private static final UUID BUSINESS=UUID.fromString("20000000-0000-0000-0000-000000000001");
    @Autowired TestRestTemplate web;
    @Autowired IsletmePaneliServisi panel;
    @Autowired RandevuIslemleri bookings;

    @Test void calismaAlanlariGoruntulenir() {
        for (String path : new String[]{"/business-calendar/explore", "/business-calendar/notifications",
            "/business-calendar/workspace", "/business-calendar/workspace?sekme=services",
            "/business-calendar/workspace?sekme=team", "/business-calendar/workspace?sekme=hours"}) {
            var response=web.getForEntity(path,String.class);
            assertEquals(200,response.getStatusCode().value(),path);
            assertNotNull(response.getBody());
            assertTrue(response.getBody().contains("QueueFlow"),path);
        }
    }
    @Test void musteriVeIsletmeGezinmeleriAyridir() {
        String customer=web.getForObject("/business-calendar/explore",String.class);
        String workspace=web.getForObject("/business-calendar/workspace",String.class);
        assertNotNull(customer);
        assertNotNull(workspace);
        assertFalse(customer.contains("href=\"/business-calendar/workspace"));
        assertFalse(workspace.contains("href=\"/business-calendar/explore"));
        assertFalse(workspace.contains("href=\"/business-calendar/notifications"));
        assertTrue(workspace.contains("Ekip ve izinler"));
        assertTrue(workspace.contains("Hizmet yönetimi"));
    }
    @Test void rehberAramasiKayitlariFiltreler() {
        assertTrue(panel.isletmeler("Mavi Studio").stream().anyMatch(b->b.id().equals(BUSINESS)));
        assertTrue(panel.isletmeler("olmayan-isletme-123").isEmpty());
        assertFalse(panel.ekip(BUSINESS).isEmpty());
        assertFalse(panel.mesai(BUSINESS).isEmpty());
    }
    @Test void genisletilmisKatalogHizmetVeEkipIcerir() {
        var catalog=panel.isletmeler("");
        assertTrue(catalog.size()>=8);
        for (int i=3;i<=8;i++) {
            UUID id=UUID.fromString("20000000-0000-0000-0000-"+String.format("%012d",i));
            assertTrue(catalog.stream().anyMatch(b->b.id().equals(id)));
            assertEquals(2,panel.ekip(id).size());
            assertEquals(2,panel.hizmetler(id).stream().filter(IsletmePaneliServisi.Hizmet::etkin).count());
            assertEquals(6,panel.mesai(id).stream().filter(IsletmePaneliServisi.Mesai::etkin).count());
        }
    }
    @Test @Transactional void hizmetVeMesaiDegisiklikleriKaynagaYansir() {
        panel.hizmetEkle(BUSINESS,"Test hizmeti",35,BigDecimal.TEN,"Açıklama");
        var service=panel.hizmetler(BUSINESS).stream().filter(s->s.ad().equals("Test hizmeti")).findFirst().orElseThrow();
        assertTrue(service.etkin());
        panel.hizmetDurumu(BUSINESS,service.id(),false);
        assertFalse(panel.hizmetler(BUSINESS).stream().filter(s->s.id().equals(service.id())).findFirst().orElseThrow().etkin());
        panel.mesaiKaydet(BUSINESS,7,LocalTime.of(10,0),LocalTime.of(14,0),true);
        assertTrue(panel.mesai(BUSINESS).stream().anyMatch(h->h.gun()==7 && h.etkin()));
        assertThrows(IllegalArgumentException.class,()->panel.mesaiKaydet(BUSINESS,1,LocalTime.NOON,LocalTime.MIDNIGHT,true));
    }
    @Test @Transactional void izinUygunSaatleriEtkilerVeKaldirilabilir() {
        var business=panel.isletmeler("Mavi Studio").stream().filter(b->b.id().equals(BUSINESS)).findFirst().orElseThrow();
        UUID employee=panel.ekip(BUSINESS).get(0).id();
        var zone=java.time.ZoneId.of(business.bolge());
        var start=LocalDateTime.now(zone).plusDays(300)
            .with(java.time.temporal.TemporalAdjusters.next(java.time.DayOfWeek.MONDAY))
            .withHour(9).withMinute(0).withSecond(0).withNano(0);
        UUID service=panel.hizmetler(BUSINESS).get(0).id();
        var slot=start.atZone(zone).toInstant();
        assertTrue(bookings.musait(service,employee,start.toLocalDate()).contains(slot));
        panel.izinEkle(business,employee,start,start.plusHours(2),"Test izni");
        assertFalse(bookings.musait(service,employee,start.toLocalDate()).contains(slot));
        var leave=panel.izinler(business).stream().filter(l->"Test izni".equals(l.neden())).findFirst().orElseThrow();
        assertEquals("APPROVED",leave.durum());
        panel.izinKaldir(BUSINESS,leave.id());
        assertTrue(bookings.musait(service,employee,start.toLocalDate()).contains(slot));
        assertTrue(panel.izinler(business).stream().anyMatch(l->l.id().equals(leave.id()) && l.durum().equals("CANCELLED")));
        assertThrows(IllegalArgumentException.class,()->panel.izinEkle(business,employee,start,start.minusHours(1),null));
    }
}
