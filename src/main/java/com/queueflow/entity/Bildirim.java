package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Bildirim extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private Kullanici kullanici;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "appointment_id") private Randevu randevu;
    @Column(name = "type", nullable = false, length = 60) private String tur;
    @Column(name = "title", nullable = false, length = 180) private String unvan;
    @Column(name = "body", nullable = false, columnDefinition = "text") private String icerik;
    @Column(name = "read_at") private Instant okunmaZamani;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    protected Bildirim() { }
    public Bildirim(UUID kimlik) { super(kimlik); }
    public Kullanici kullaniciyiAl() { return kullanici; } public void kullaniciyiAyarla(Kullanici deger) { kullanici = deger; }
    public Randevu randevuyuAl() { return randevu; } public void randevuyuAyarla(Randevu deger) { randevu = deger; }
    public String turuAl() { return tur; } public void turuAyarla(String deger) { tur = deger; }
    public String unvaniAl() { return unvan; } public void unvaniAyarla(String deger) { unvan = deger; }
    public String icerigiAl() { return icerik; } public void icerigiAyarla(String deger) { icerik = deger; }
    public Instant okunmaZamaniniAl() { return okunmaZamani; } public void okunmaZamaniniAyarla(Instant deger) { okunmaZamani = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
}






