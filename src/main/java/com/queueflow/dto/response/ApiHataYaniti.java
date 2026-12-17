package com.queueflow.dto.response;

import java.time.Instant;

public record ApiHataYaniti(Instant zamanDamgasi, int durum, String kod, String mesaj, String yol) { }






