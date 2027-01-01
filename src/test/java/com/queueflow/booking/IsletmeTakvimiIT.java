package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class IsletmeTakvimiIT {
    @Autowired RandevuIslemleri service;
    @Autowired JdbcTemplate db;
    private UUID id(String prefix, int n) { return UUID.fromString(prefix+"0000000-0000-0000-0000-00000000000"+n); }
    private final UUID customer = id("1",1), business = id("2",1), employee = id("3",1), offering = id("4",1);
    private LocalDate day() { return LocalDate.now(ZoneId.of("Europe/Istanbul")).plusDays(7).with(java.time.temporal.TemporalAdjusters.next(DayOfWeek.MONDAY)); }
    private Instant start() { return day().atTime(9,0).atZone(ZoneId.of("Europe/Istanbul")).toInstant(); }
    @Test void katalogVeMusaitlik() {
        assertTrue(service.isletmeler().size() >= 2);
        assertEquals(2,service.hizmetler(business).size());
        assertEquals(2,service.calisanlar(business).size());
        assertTrue(service.musait(offering,employee,day()).contains(start()));
        assertTrue(service.musait(offering,employee,day().plusDays(5)).isEmpty());
    }
    @Test void olusturIptalVeYenidenAyir() {
        UUID booking = service.olustur(customer,offering,employee,start(),"Not");
        assertTrue(service.listele(customer).stream().anyMatch(r -> r.id().equals(booking)));
        assertFalse(service.musait(offering,employee,day()).contains(start()));
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,offering,employee,start(),null));
        service.degistir(customer,booking,"CANCELLED");
        assertTrue(service.musait(offering,employee,day()).contains(start()));
        assertNotEquals(booking,service.olustur(customer,offering,employee,start(),null));
        assertEquals(2,db.queryForObject("select count(*) from appointment_status_history where appointment_id=?",Integer.class,booking));
        assertEquals(2,db.queryForObject("select count(*) from notifications where appointment_id=?",Integer.class,booking));
    }
    @Test void calisanVeHizmetAyniIsletmeyeAitOlmali() {
        assertThrows(IllegalArgumentException.class,() -> service.musait(offering,id("3",3),day()));
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,id("4",3),employee,start(),null));
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,offering,UUID.randomUUID(),start(),null));
    }
    @Test void izinVeTatilMusaitligiEtkiler() {
        db.update("insert into employee_leaves(id,business_employee_id,starts_at,ends_at,status) values (?,?,?,?, 'APPROVED')",
            UUID.randomUUID(),employee,java.sql.Timestamp.from(start()),java.sql.Timestamp.from(start().plusSeconds(1800)));
        assertFalse(service.musait(offering,employee,day()).contains(start()));
        assertTrue(service.musait(offering,id("3",2),day()).contains(start()));
        db.update("insert into business_holidays(id,business_id,starts_at,ends_at) values (?,?,?,?)",
            UUID.randomUUID(),business,java.sql.Timestamp.from(start()),java.sql.Timestamp.from(start().plusSeconds(3600)));
        assertFalse(service.musait(offering,id("3",2),day()).contains(start()));
    }
    @Test void gecersizDurumVeDegerlendirmeReddedilir() {
        UUID booking = service.olustur(customer,offering,employee,start(),null);
        assertThrows(IllegalArgumentException.class,() -> service.degistir(customer,booking,"COMPLETED"));
        assertThrows(IllegalArgumentException.class,() -> service.degistir(customer,booking,"UNKNOWN"));
        assertThrows(IllegalArgumentException.class,() -> service.degerlendir(customer,booking,5,""));
        assertThrows(IllegalArgumentException.class,() -> service.degerlendir(customer,booking,0,""));
        service.degistir(customer,booking,"CANCELLED");
        assertThrows(IllegalArgumentException.class,() -> service.degistir(customer,booking,"CANCELLED"));
    }
    @Test void tamamlananRandevuBirKezDegerlendirilir() {
        UUID booking = service.olustur(customer,offering,employee,start(),null);
        db.update("update appointments set status='COMPLETED' where id=?",booking);
        service.degerlendir(customer,booking,5,"Güzel hizmet");
        assertEquals(1,db.queryForObject("select count(*) from reviews where appointment_id=?",Integer.class,booking));
        assertThrows(IllegalArgumentException.class,() -> service.degerlendir(customer,booking,4,null));
    }
    @Test void gecmisVeUzunNotReddedilir() {
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,offering,employee,Instant.EPOCH,null));
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,offering,employee,start(),"x".repeat(2001)));
    }
    @Test void randevuYeniSaateTasinirVeEskiSaatBosalir() {
        UUID booking = service.olustur(customer,offering,employee,start(),null);
        Instant next = start().plusSeconds(1800);
        assertTrue(service.yenidenPlanlamaSaatleri(customer,booking,day()).contains(next));
        service.yenidenPlanla(customer,booking,next);
        assertTrue(service.musait(offering,employee,day()).contains(start()));
        assertFalse(service.musait(offering,employee,day()).contains(next));
        assertThrows(IllegalArgumentException.class,() -> service.yenidenPlanla(customer,booking,Instant.EPOCH));
    }
    @Test void iptalEdilenRandevuTasinamaz() {
        UUID booking = service.olustur(customer,offering,employee,start(),null);
        service.degistir(customer,booking,"CANCELLED");
        assertTrue(service.yenidenPlanlamaSaatleri(customer,booking,day()).isEmpty());
        assertThrows(IllegalArgumentException.class,() -> service.yenidenPlanla(customer,booking,start().plusSeconds(1800)));
    }
    @Test void eksikVeGecersizRandevuBilgileriReddedilir() {
        UUID unknown = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,() -> service.yenidenPlanla(customer,unknown,null));
        assertThrows(IllegalArgumentException.class,() -> service.yenidenPlanla(customer,unknown,start()));
        assertTrue(service.yenidenPlanlamaSaatleri(customer,unknown,day()).isEmpty());
        assertThrows(IllegalArgumentException.class,() -> service.olustur(customer,offering,employee,null,null));
        assertThrows(IllegalArgumentException.class,() -> service.olustur(unknown,offering,employee,start(),null));
        assertThrows(IllegalArgumentException.class,() -> service.degerlendir(customer,unknown,6,null));
        assertThrows(IllegalArgumentException.class,() -> service.degerlendir(customer,unknown,3,"x".repeat(2001)));
    }
    @Test void baslayanRandevuIptalEdilemezAmaTamamlanabilir() {
        UUID booking = service.olustur(customer,offering,employee,start(),null);
        var afterStart = new RandevuIslemleri(db,Clock.fixed(start().plusSeconds(1),ZoneOffset.UTC));
        assertThrows(IllegalArgumentException.class,() -> afterStart.degistir(customer,booking,"CANCELLED"));
        assertThrows(IllegalArgumentException.class,() -> afterStart.yenidenPlanla(customer,booking,start().plusSeconds(1800)));
        afterStart.degistir(customer,booking,"COMPLETED");
        assertEquals("COMPLETED",service.listele(customer).stream().filter(r -> r.id().equals(booking)).findFirst().orElseThrow().durum());
        service.degerlendir(customer,booking,1,null);
        assertEquals(1,db.queryForObject("select count(*) from reviews where appointment_id=?",Integer.class,booking));
    }
}
