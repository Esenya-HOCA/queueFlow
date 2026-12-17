package com.queueflow.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KullaniciKayitIstegi(
        @NotBlank @Email @Size(max = 320) String eposta,
        @NotBlank @Size(min = 12, max = 72) String parola,
        @NotBlank @Size(max = 100) String ad,
        @NotBlank @Size(max = 100) String soyad,
        @Size(max = 40) String telefon) { }






