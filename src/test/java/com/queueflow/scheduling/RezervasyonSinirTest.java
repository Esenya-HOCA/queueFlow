package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.*;
import java.util.List;
import static com.queueflow.scheduling.RezervasyonKurallari.*;
import static org.junit.jupiter.api.Assertions.*;

class RezervasyonSinirTest {
    private final Instant now = Instant.parse("2030-01-07T05:00:00Z");
    private final Instant start = Instant.parse("2030-01-07T06:00:00Z");
    private final ZoneId zone = ZoneId.of("Europe/Istanbul");
    private final List<Mesai> hours = List.of(new Mesai(DayOfWeek.MONDAY,LocalTime.of(9,0),LocalTime.of(17,0)));
    @ParameterizedTest
    @CsvSource({"-1,30,MESAI_DISI","0,30,UYGUN","1,30,UYGUN","450,30,UYGUN",
        "451,30,MESAI_DISI","480,1,MESAI_DISI","0,0,GECERSIZ_ZAMAN","0,-1,GECERSIZ_ZAMAN",
        "0,480,UYGUN","0,481,MESAI_DISI","1440,30,MESAI_DISI"})
    void mesaiSinirlari(long offset, int duration, String expected) {
        assertEquals(expected,kontrol(now,start.plusSeconds(offset*60),duration,zone,hours,List.of(),List.of()));
    }
    @Test void bosVeGecmisZamanReddedilir() {
        assertEquals("GECERSIZ_ZAMAN",kontrol(now,null,30,zone,hours,List.of(),List.of()));
        assertEquals("GECERSIZ_ZAMAN",kontrol(now,now,30,zone,hours,List.of(),List.of()));
        assertEquals("GECERSIZ_ZAMAN",kontrol(now,now.minusSeconds(1),30,zone,hours,List.of(),List.of()));
    }
    @ParameterizedTest
    @CsvSource({"-1800,UYGUN","-1799,SAAT_DOLU","0,SAAT_DOLU","1799,SAAT_DOLU","1800,UYGUN"})
    void yarimAcikAraliklar(long offset,String expected) {
        var booked = List.of(new Aralik(start,start.plusSeconds(1800)));
        // Move the requested interval relative to an appointment inside working hours.
        var middle = start.plusSeconds(3600);
        booked = List.of(new Aralik(middle,middle.plusSeconds(1800)));
        assertEquals(expected,kontrol(now,middle.plusSeconds(offset),30,zone,hours,List.of(),booked));
    }
    @Test void izinCakismadanOnceDegerlendirilir() {
        var period = new Aralik(start,start.plusSeconds(1800));
        assertEquals("IZIN",kontrol(now,start,30,zone,hours,List.of(period),List.of(period)));
        assertEquals("UYGUN",kontrol(now,start.plusSeconds(1800),30,zone,hours,List.of(period),List.of()));
    }
    @Test void mesaiOlmadigindaKapali() {
        assertEquals("MESAI_DISI",kontrol(now,start,30,zone,List.of(),List.of(),List.of()));
    }
}
