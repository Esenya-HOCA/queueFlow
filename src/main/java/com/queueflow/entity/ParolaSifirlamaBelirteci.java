package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "password_reset_tokens")
public class ParolaSifirlamaBelirteci extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private Kullanici kullanici;
    @Column(name = "token_hash", nullable = false, length = 255) private String belirteçOzeti;
    @Column(name = "expires_at", nullable = false) private Instant sonKullanmaZamani;
    @Column(name = "used_at") private Instant kullanilmaZamani;
    protected ParolaSifirlamaBelirteci() { }
    public ParolaSifirlamaBelirteci(UUID kimlik) { super(kimlik); }
    public Kullanici kullaniciyiAl() { return kullanici; } public void kullaniciyiAyarla(Kullanici deger) { kullanici = deger; }
    public String belirteçOzetiniAl() { return belirteçOzeti; } public void belirteçOzetiniAyarla(String deger) { belirteçOzeti = deger; }
    public Instant sonKullanmaZamaniniAl() { return sonKullanmaZamani; } public void sonKullanmaZamaniniAyarla(Instant deger) { sonKullanmaZamani = deger; }
    public Instant kullanilmaZamaniniAl() { return kullanilmaZamani; } public void kullanilmaZamaniniAyarla(Instant deger) { kullanilmaZamani = deger; }
}






