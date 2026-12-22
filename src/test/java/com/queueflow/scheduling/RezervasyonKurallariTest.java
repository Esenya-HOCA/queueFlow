package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static com.queueflow.scheduling.RezervasyonKurallari.*;

class RezervasyonKurallariTest {
    private final Instant now = Instant.parse("2030-01-07T05:00:00Z");
    private final Instant start = Instant.parse("2030-01-07T06:00:00Z");
    private final List<Mesai> hours = List.of(new Mesai(DayOfWeek.MONDAY, LocalTime.of(9,0), LocalTime.of(17,0)));
    private String check(Instant time, List<Aralik> leaves, List<Aralik> bookings) {
        return kontrol(now, time, 30, ZoneId.of("Europe/Istanbul"), hours, leaves, bookings);
    }
    @Test void uygunVeGecmisZamanKontrolEdilir() {
        assertEquals("UYGUN", check(start, List.of(), List.of()));
        assertEquals("GECERSIZ_ZAMAN", check(now, List.of(), List.of()));
    }
    @Test void mesaiDisindakiSaatlerKontrolEdilir() {
        assertEquals("MESAI_DISI", check(start.minusSeconds(60), List.of(), List.of()));
        assertEquals("UYGUN", check(start.plusSeconds(27000), List.of(), List.of()));
        assertEquals("MESAI_DISI", check(start.plusSeconds(28740), List.of(), List.of()));
    }
    @Test void izinVeCakismaKontrolEdilir() {
        var slot = new Aralik(start, start.plusSeconds(1800));
        assertEquals("IZIN", check(start, List.of(slot), List.of()));
        assertEquals("SAAT_DOLU", check(start, List.of(), List.of(slot)));
        assertEquals("UYGUN", check(start.plusSeconds(1800), List.of(), List.of(slot)));
    }
}
