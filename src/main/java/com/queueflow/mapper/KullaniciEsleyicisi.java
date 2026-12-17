package com.queueflow.mapper;

import com.queueflow.dto.response.KullaniciYaniti;
import com.queueflow.entity.Kullanici;
import org.springframework.stereotype.Component;

@Component
public class KullaniciEsleyicisi {
    public KullaniciYaniti yanitaDonustur(Kullanici kullanici) {
        return new KullaniciYaniti(kullanici.kimligiAl(), kullanici.epostayiAl(), kullanici.adiAl(), kullanici.soyadiAl(), kullanici.telefonuAl(), kullanici.roluAl(), kullanici.etkinMi());
    }
}






