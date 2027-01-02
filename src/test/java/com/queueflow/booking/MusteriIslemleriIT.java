package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class MusteriIslemleriIT {
    private static final UUID CUSTOMER=UUID.fromString("10000000-0000-0000-0000-000000000001");
    private static final UUID BUSINESS=UUID.fromString("20000000-0000-0000-0000-000000000001");
    @Autowired MusteriIslemleri customers;
    @Autowired IsletmePaneliServisi businesses;
    @Autowired RandevuIslemleri bookings;
    @Autowired TestRestTemplate web;
    @Autowired JdbcTemplate db;

    @Test void yeniEkranlarGoruntulenir() {
        for (String path:new String[]{"/business-calendar/profile","/business-calendar/complaints",
            "/business-calendar/notifications","/business-calendar/operations",
            "/business-calendar/history/"+UUID.randomUUID(),"/business-calendar/workspace?sekme=profile"}) {
            var response=web.getForEntity(path,String.class);
            assertEquals(200,response.getStatusCode().value(),path);
            assertNotNull(response.getBody());
        }
    }
    @Test @Transactional void profilSikayetVeYanitKaydedilir() {
        customers.profilKaydet(CUSTOMER,"Test","Müşteri","555");
        assertEquals("Test",customers.profil(CUSTOMER).ad());
        customers.sikayetEkle(CUSTOMER,"Test konusu","Test açıklaması",null);
        var complaint=customers.sikayetler(CUSTOMER).stream().filter(c->c.konu().equals("Test konusu")).findFirst().orElseThrow();
        assertEquals("OPEN",complaint.durum());
        customers.sikayetYanitla(CUSTOMER,complaint.id(),"RESOLVED","Çözüldü");
        assertTrue(customers.sikayetler(CUSTOMER).stream().anyMatch(c->c.id().equals(complaint.id()) && c.durum().equals("RESOLVED")));
    }
    @Test @Transactional void bildirimOkunurKategoriVeIsletmeDuzenlenir() {
        UUID notification=UUID.randomUUID();
        db.update("insert into notifications(id,user_id,type,title,body) values (?,?,'APPOINTMENT','Test','Test')",notification,CUSTOMER);
        customers.okundu(CUSTOMER,notification);
        assertTrue(customers.bildirimler(CUSTOMER).stream().anyMatch(n->n.id().equals(notification) && n.okundu()));
        customers.kategoriKaydet(null,"Test kategori","Açıklama");
        assertTrue(customers.kategoriler().stream().anyMatch(c->c.ad().equals("Test kategori")));
        businesses.profilKaydet(BUSINESS,"Test işletme","Açıklama","İstanbul","555");
        assertEquals("Test işletme",businesses.profil(BUSINESS).ad());
        var service=businesses.hizmetler(BUSINESS).get(0);
        businesses.hizmetKaydet(BUSINESS,service.id(),"Test hizmet",40,java.math.BigDecimal.TEN,"Açıklama");
        assertTrue(businesses.hizmetler(BUSINESS).stream().anyMatch(s->s.id().equals(service.id()) && s.dakika()==40));
        var employee=businesses.ekip(BUSINESS).get(0);
        businesses.ekipKaydet(BUSINESS,employee.id(),"Test unvan",true);
        assertTrue(businesses.ekip(BUSINESS).stream().anyMatch(e->e.id().equals(employee.id()) && e.unvan().equals("Test unvan")));
        assertTrue(bookings.gecmis(CUSTOMER,UUID.randomUUID()).isEmpty());
    }
    @Test void gecersizFormlarReddedilir() {
        assertThrows(IllegalArgumentException.class,()->customers.profilKaydet(CUSTOMER," ","Soyad",null));
        assertThrows(IllegalArgumentException.class,()->customers.profilKaydet(CUSTOMER,"Ad","x".repeat(101),null));
        assertThrows(IllegalArgumentException.class,()->customers.sikayetEkle(CUSTOMER,"","Açıklama",null));
        assertThrows(IllegalArgumentException.class,()->customers.sikayetEkle(CUSTOMER,"Konu","x".repeat(4001),null));
        assertThrows(IllegalArgumentException.class,()->customers.sikayetEkle(CUSTOMER,"Konu","Açıklama",UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,()->customers.sikayetYanitla(CUSTOMER,UUID.randomUUID(),null,"Yanıt"));
        assertThrows(IllegalArgumentException.class,()->customers.okundu(CUSTOMER,UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,()->customers.kategoriKaydet(null," ",null));
        assertThrows(IllegalArgumentException.class,()->businesses.profilKaydet(BUSINESS,"Ad",null," ",null));
        assertThrows(IllegalArgumentException.class,()->businesses.hizmetKaydet(BUSINESS,UUID.randomUUID(),"Ad",0,java.math.BigDecimal.ONE,null));
        assertThrows(IllegalArgumentException.class,()->businesses.ekipKaydet(BUSINESS,UUID.randomUUID()," ",true));
    }
}
