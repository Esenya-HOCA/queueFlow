package com.queueflow.dto.response;

import java.util.UUID;

public record KullaniciYaniti(UUID kimlik, String eposta, String ad, String soyad, String telefon, String rol, boolean etkin) { }






