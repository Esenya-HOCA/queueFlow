package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TakvimControllerTest {
    private final UUID id = UUID.randomUUID();
    private final Instant start = Instant.parse("2030-01-07T06:00:00Z");
    private final DemoTakvim calendar = new DemoTakvim(null, Clock.systemUTC()) {
        @Override public List<Instant> oneriler() { return List.of(start); }
        @Override public List<Kayit> listele() { return List.of(new Kayit(id,start,start.plusSeconds(1800),"CONFIRMED")); }
    };
    @Test void randevuGorunumuKimligiVeBaslangiciKorur() {
        var model = new ExtendedModelMap();
        assertEquals("calendar", new TakvimController(calendar).takvim(model));
        assertEquals(List.of(new TakvimController.Gorunum(id,"07.01.2030 09:00","CONFIRMED",start)),model.get("kayitlar"));
        assertEquals(List.of(new TakvimController.Secenek(start.toString(),"07.01.2030 09:00")),model.get("oneriler"));
    }
}
