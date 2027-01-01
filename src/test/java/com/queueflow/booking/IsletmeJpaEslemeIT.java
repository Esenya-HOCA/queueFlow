package com.queueflow.booking;

import com.queueflow.entity.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class IsletmeJpaEslemeIT {
    @Autowired EntityManager em;
    @Autowired JdbcTemplate db;
    @Autowired RandevuIslemleri service;
    private final UUID business = UUID.fromString("20000000-0000-0000-0000-000000000001");
    private final UUID offering = UUID.fromString("40000000-0000-0000-0000-000000000001");
    private final UUID employee = UUID.fromString("30000000-0000-0000-0000-000000000001");
    private final UUID customer = UUID.fromString("10000000-0000-0000-0000-000000000001");

    @Test void katalogVeCalismaSaatleriVeritabanindanEslenir() {
        var b = em.find(Isletme.class,business);
        assertEquals("Mavi Studio",b.adiAl());
        assertEquals("Europe/Istanbul",b.saatDiliminiAl());
        assertEquals("hair-beauty",b.kategoriyiAl().kisaAdiAl());
        var s = em.find(Hizmet.class,offering);
        assertEquals(business,s.isletmeyiAl().kimligiAl());
        assertEquals(30,s.sureDakikayiAl());
        assertTrue(s.aktifMi());
        var e = em.find(IsletmeCalisani.class,employee);
        assertEquals(business,e.isletmeyiAl().kimligiAl());
        assertTrue(e.aktifMi());
        UUID hourId = db.queryForObject("select id from business_working_hours where business_id=? and day_of_week=1",UUID.class,business);
        var hours = em.find(IsletmeCalismaSaati.class,hourId);
        assertEquals(1,hours.haftaninGununuAl());
        assertEquals(LocalTime.of(9,0),hours.acilisSaatiniAl());
        assertEquals(LocalTime.of(17,0),hours.kapanisSaatiniAl());
    }
    @Test void randevuGecmisiBildirimVeDegerlendirmeEslenir() {
        ZoneId zone = ZoneId.of("Europe/Istanbul");
        LocalDate day = LocalDate.now(zone).plusDays(7).with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        Instant start = day.atTime(9,0).atZone(zone).toInstant();
        UUID id = service.olustur(customer,offering,employee,start,"Randevu notu");
        var booking = em.find(Randevu.class,id);
        assertEquals(start,booking.baslangicZamaniniAl());
        assertEquals(start.plusSeconds(1800),booking.bitisZamaniniAl());
        assertEquals("CONFIRMED",booking.durumuAl());
        assertEquals("Randevu notu",booking.musteriNotunuAl());
        UUID historyId = db.queryForObject("select id from appointment_status_history where appointment_id=?",UUID.class,id);
        var history = em.find(RandevuDurumGecmisi.class,historyId);
        assertEquals(id,history.randevuyuAl().kimligiAl());
        assertEquals("CONFIRMED",history.sonrakiDurumuAl());
        UUID notificationId = db.queryForObject("select id from notifications where appointment_id=?",UUID.class,id);
        var notification = em.find(Bildirim.class,notificationId);
        assertEquals(id,notification.randevuyuAl().kimligiAl());
        assertEquals("APPOINTMENT",notification.turuAl());
        db.update("update appointments set status='COMPLETED' where id=?",id);
        service.degerlendir(customer,id,5,"İyi hizmet");
        UUID reviewId = db.queryForObject("select id from reviews where appointment_id=?",UUID.class,id);
        var review = em.find(Degerlendirme.class,reviewId);
        assertEquals(5,review.puaniAl());
        assertEquals("İyi hizmet",review.yorumuAl());
        assertEquals("PENDING",review.moderasyonDurumunuAl());
    }
}
