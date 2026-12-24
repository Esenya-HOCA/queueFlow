package com.queueflow.scheduling;

import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TakvimControllerTest {
    @Test void randevuGorunumuKimligiVeBaslangiciKorur() {
        var takvim = mock(DemoTakvim.class);
        var kimlik = UUID.randomUUID();
        var baslangic = Instant.parse("2030-01-07T06:00:00Z");
        when(takvim.oneriler()).thenReturn(List.of(baslangic));
        when(takvim.listele()).thenReturn(List.of(
            new DemoTakvim.Kayit(kimlik, baslangic, baslangic.plusSeconds(1800), "CONFIRMED")));
        var model = new ExtendedModelMap();
        assertEquals("calendar", new TakvimController(takvim).takvim(model));
        assertEquals(List.of(new TakvimController.Gorunum(kimlik, "07.01.2030 09:00", "CONFIRMED", baslangic)),
            model.get("kayitlar"));
    }
}