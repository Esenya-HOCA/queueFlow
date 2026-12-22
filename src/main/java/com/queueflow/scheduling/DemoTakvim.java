package com.queueflow.scheduling;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.IntStream;

/** A synthetic single-employee calendar for the CI demonstration. */
@Service
public class DemoTakvim {
    public record Kayit(UUID id, Instant baslangic, Instant bitis, String durum) {}
    private final JdbcTemplate db;
    private final Clock saat;
    private static final ZoneId BOLGE = ZoneId.of("Europe/Istanbul");
    private static final List<RezervasyonKurallari.Mesai> MESAI = IntStream.rangeClosed(1, 5)
        .mapToObj(g -> new RezervasyonKurallari.Mesai(DayOfWeek.of(g), LocalTime.of(9,0), LocalTime.of(17,0))).toList();
    public DemoTakvim(JdbcTemplate db, Clock saat) { this.db = db; this.saat = saat; }

    public List<Kayit> listele() {
        return db.query("select id, starts_at, ends_at, status from demo_bookings order by starts_at",
            (rs, n) -> new Kayit(rs.getObject("id", UUID.class), rs.getTimestamp("starts_at").toInstant(),
                    rs.getTimestamp("ends_at").toInstant(), rs.getString("status")));
    }
    @Transactional
    public UUID ayirt(Instant baslangic) {
        var dolu = listele().stream().filter(k -> k.durum().equals("CONFIRMED"))
            .map(k -> new RezervasyonKurallari.Aralik(k.baslangic(), k.bitis())).toList();
        String sonuc = RezervasyonKurallari.kontrol(saat.instant(), baslangic, 30, BOLGE, MESAI, List.of(), dolu);
        if (!sonuc.equals("UYGUN")) throw new IllegalArgumentException(sonuc);
        UUID id = UUID.randomUUID();
        db.update("insert into demo_bookings(id, starts_at, ends_at, status) values (?, ?, ?, 'CONFIRMED')",
            id, java.sql.Timestamp.from(baslangic), java.sql.Timestamp.from(baslangic.plusSeconds(1800)));
        return id;
    }
    public void iptal(UUID id) {
        if (db.update("update demo_bookings set status='CANCELLED' where id=? and status='CONFIRMED'", id) != 1)
            throw new IllegalArgumentException("KAYIT_YOK");
    }
    public List<Instant> oneriler() {
        LocalDate gun = LocalDate.now(saat.withZone(BOLGE)).plusDays(1);
        while (gun.getDayOfWeek().getValue() > 5) gun = gun.plusDays(1);
        LocalDate secilen = gun;
        var dolu = listele().stream().filter(k -> k.durum().equals("CONFIRMED"))
            .map(k -> new RezervasyonKurallari.Aralik(k.baslangic(), k.bitis())).toList();
        return IntStream.range(0,16).mapToObj(i -> secilen.atTime(9,0).plusMinutes(i * 30L).atZone(BOLGE).toInstant())
            .filter(t -> RezervasyonKurallari.kontrol(saat.instant(), t, 30, BOLGE, MESAI, List.of(), dolu).equals("UYGUN")).toList();
    }
}
