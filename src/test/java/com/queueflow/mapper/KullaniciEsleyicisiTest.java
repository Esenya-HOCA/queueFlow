package com.queueflow.mapper;

import com.queueflow.entity.Kullanici;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class KullaniciEsleyicisiTest {
    @Test void kullaniciYanitiAlanlariKorur() {
        UUID id = UUID.randomUUID();
        var user = new Kullanici(id);
        user.epostayiAyarla("deniz@example.invalid");
        user.adiAyarla("Deniz"); user.soyadiAyarla("Yılmaz");
        user.telefonuAyarla("555"); user.roluAyarla("CUSTOMER"); user.etkinligiAyarla(true);
        var response = new KullaniciEsleyicisi().yanitaDonustur(user);
        assertEquals(id,response.kimlik());
        assertEquals("Deniz",response.ad()); assertEquals("Yılmaz",response.soyad());
        assertEquals("deniz@example.invalid",response.eposta());
        assertEquals("555",response.telefon()); assertEquals("CUSTOMER",response.rol());
        assertTrue(response.etkin());
    }
}
