package com.queueflow.booking;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.BigDecimal;
import java.time.*;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.RowMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Unit tests for business validation failures, without a database or browser. */
class IsKuraliHataTest {
    private final JdbcTemplate db=mock(JdbcTemplate.class);
    private final Clock clock=Clock.fixed(Instant.parse("2030-01-07T06:00:00Z"),ZoneOffset.UTC);
    private final IsletmePaneliServisi panel=new IsletmePaneliServisi(db,clock);
    private final MusteriIslemleri customers=new MusteriIslemleri(db);
    private final RandevuIslemleri bookings=new RandevuIslemleri(db,clock);
    private final UUID business=UUID.randomUUID(), employee=UUID.randomUUID(), id=UUID.randomUUID();
    private final IsletmePaneliServisi.Isletme b=new IsletmePaneliServisi.Isletme(business,"İşletme","Kategori","Adres","Europe/Istanbul");

    private void hata(String message, org.junit.jupiter.api.function.Executable action) {
        assertEquals(message,assertThrows(IllegalArgumentException.class,action).getMessage());
    }
    @Test void isletmeVeHizmetAlanlariDogrulanir() {
        hata("İşletme bilgilerini kontrol edin.",()->panel.profilKaydet(business,null,null,"Adres",null));
        hata("İşletme bilgilerini kontrol edin.",()->panel.profilKaydet(business,"Ad",null," ",null));
        hata("İşletme bilgilerini kontrol edin.",()->panel.profilKaydet(business,"Ad","x".repeat(4001),"Adres",null));
        hata("Hizmet bilgilerini kontrol edin.",()->panel.hizmetEkle(business,"Ad",4,BigDecimal.ONE,null));
        hata("Hizmet bilgilerini kontrol edin.",()->panel.hizmetEkle(business,"Ad",30,BigDecimal.valueOf(-1),null));
        hata("Hizmet bilgilerini kontrol edin.",()->panel.hizmetKaydet(business,id,"Ad",30,null,null));
        hata("Hizmet bilgilerini kontrol edin.",()->panel.hizmetKaydet(business,id,"Ad",30,new BigDecimal("10000000000"),null));
        verifyNoInteractions(db);
    }
    @Test void bulunamayanKayitlarVeEkipDurumu() {
        hata("İşletme bulunamadı.",()->panel.profilKaydet(business,"Ad",null,"Adres",null));
        hata("Hizmet bulunamadı.",()->panel.hizmetKaydet(business,id,"Ad",30,BigDecimal.ONE,null));
        hata("Hizmet bulunamadı.",()->panel.hizmetDurumu(business,id,false));
        hata("Unvanı kontrol edin.",()->panel.ekipKaydet(business,employee," ",true));
        hata("Çalışan bulunamadı.",()->panel.ekipKaydet(business,employee,"Uzman",true));
        when(db.queryForObject(anyString(),eq(Integer.class),eq(employee))).thenReturn(1);
        hata("Gelecek randevuları olan çalışan pasifleştirilemez.",()->panel.ekipKaydet(business,employee,"Uzman",false));
    }
    @Test void izinVeMesaiSinirlari() {
        var start=LocalDateTime.of(2030,1,8,10,0);
        hata("İzin tarihlerini ve açıklamayı kontrol edin.",()->panel.izinEkle(b,employee,start,start,null));
        hata("İzin gelecekte ve geçerli bir aralıkta olmalıdır.",()->panel.izinEkle(b,employee,start.minusDays(3),start.minusDays(3).plusHours(1),null));
        hata("Çalışan bulunamadı.",()->panel.izinEkle(b,employee,start,start.plusHours(1),null));
        hata("Onaylı izin bulunamadı.",()->panel.izinKaldir(business,id));
        hata("Açılış saati kapanıştan önce olmalıdır.",()->panel.mesaiKaydet(business,0,LocalTime.NOON,LocalTime.MAX,true));
        when(db.queryForObject(anyString(),eq(Integer.class),eq(business),eq(1))).thenReturn(2);
        hata("Birden fazla aralığı olan gün bu ekrandan değiştirilemez.",()->panel.mesaiKaydet(business,1,LocalTime.of(9,0),LocalTime.of(17,0),true));
        hata("Yalnızca başlamış, onaylı randevular tamamlanabilir.",()->panel.tamamla(business,id));
    }
    @Test void musteriFormlariVeKategoriHatalari() {
        hata("Profil bilgilerini kontrol edin.",()->customers.profilKaydet(id,"","Soyad",null));
        hata("Profil bilgilerini kontrol edin.",()->customers.profilKaydet(id,"Ad","Soyad","1".repeat(41)));
        hata("Konu ve açıklamayı kontrol edin.",()->customers.sikayetEkle(id,"Konu"," ",null));
        hata("Randevu bulunamadı.",()->customers.sikayetEkle(id,"Konu","Açıklama",employee));
        hata("Bildirim bulunamadı.",()->customers.okundu(id,employee));
        hata("Durum ve yanıtı kontrol edin.",()->customers.sikayetYanitla(id,employee,"OPEN","Yanıt"));
        hata("Şikâyet bulunamadı.",()->customers.sikayetYanitla(id,employee,"RESOLVED","Yanıt"));
        hata("Kategori bilgilerini kontrol edin.",()->customers.kategoriKaydet(null," ",null));
        hata("Kategori bulunamadı.",()->customers.kategoriKaydet(employee,"Kategori",null));
    }
    @Test void randevuIslemleriGecersizGirdileriReddeder() {
        hata("Başlangıç zamanı gerekli.",()->bookings.yenidenPlanla(id,employee,null));
        hata("Randevu bulunamadı.",()->bookings.yenidenPlanla(id,employee,clock.instant()));
        hata("Geçersiz randevu bilgisi.",()->bookings.olustur(id,business,employee,null,null));
        hata("Geçersiz durum.",()->bookings.degistir(id,employee,"UNKNOWN"));
        hata("Geçersiz durum.",()->bookings.degistir(id,employee,null));
        hata("Randevu bulunamadı veya durum değiştirilemez.",()->bookings.degistir(id,employee,"CANCELLED"));
        hata("Geçersiz değerlendirme.",()->bookings.degerlendir(id,employee,0,null));
        hata("Tamamlanmış randevu bulunamadı.",()->bookings.degerlendir(id,employee,5,null));
    }
    @Test void baslamamisRandevuTamamlanamaz() {
        when(db.queryForList(anyString(),eq(id),eq(business))).thenReturn(List.of(
            Map.of("status","CONFIRMED","starts_at",Timestamp.from(clock.instant().plusSeconds(3600)))));
        hata("Randevu henüz başlamadı.",()->bookings.degistir(business,id,"COMPLETED"));
        hata("Yalnızca başlamış, onaylı randevular tamamlanabilir.",()->panel.tamamla(business,id));
    }
    @Test void baslayanRandevuIptalEdilemez() {
        when(db.queryForList(anyString(),eq(id),eq(business))).thenReturn(List.of(
            Map.of("status","CONFIRMED","starts_at",Timestamp.from(clock.instant().minusSeconds(1)))));
        hata("Başlayan randevu iptal edilemez.",()->bookings.degistir(business,id,"CANCELLED"));
    }
    @Test void onayliIzinleCakisanIzinEklenemez() {
        doReturn(List.of(employee)).when(db).query(anyString(),org.mockito.ArgumentMatchers.<RowMapper<UUID>>any(),eq(employee),eq(business));
        when(db.queryForObject(anyString(),eq(Integer.class),eq(employee),any())).thenReturn(0);
        when(db.queryForObject(anyString(),eq(Integer.class),eq(employee),any(),any())).thenReturn(1);
        var start=LocalDateTime.of(2030,1,8,10,0);
        hata("Bu aralıkta randevu veya onaylı izin bulunuyor.",()->panel.izinEkle(b,employee,start,start.plusHours(1),null));
    }
    @Test void yenidenPlanlamaIcinDurumDegismisseIslemDurur() {
        when(db.queryForList(contains("select employee_id,service_id,status,starts_at"),eq(id),eq(business)))
            .thenReturn(List.of(Map.of("employee_id",employee,"service_id",UUID.randomUUID())));
        doReturn(List.of(employee)).when(db).query(anyString(),org.mockito.ArgumentMatchers.<RowMapper<UUID>>any(),eq(employee));
        hata("Randevu yeniden planlanamaz.",()->bookings.yenidenPlanla(business,id,clock.instant().plusSeconds(3600)));
    }
}
