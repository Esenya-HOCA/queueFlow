package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "complaints")
public class Sikayet extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "reporter_user_id", nullable = false) private Kullanici bildiren;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "business_id") private Isletme isletme;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "appointment_id") private Randevu randevu;
    @Column(name = "subject", nullable = false, length = 180) private String konu;
    @Column(name = "description", nullable = false, columnDefinition = "text") private String aciklama;
    @Column(name = "status", nullable = false, length = 30) private String durum;
    @Column(name = "resolution_note", columnDefinition = "text") private String cozumNotu;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    @Column(name = "updated_at", nullable = false) private Instant guncellenmeZamani;
    protected Sikayet() { }
    public Sikayet(UUID kimlik) { super(kimlik); }
    public Kullanici bildireniAl() { return bildiren; } public void bildireniAyarla(Kullanici deger) { bildiren = deger; }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public Randevu randevuyuAl() { return randevu; } public void randevuyuAyarla(Randevu deger) { randevu = deger; }
    public String konuyuAl() { return konu; } public void konuyuAyarla(String deger) { konu = deger; }
    public String aciklamayiAl() { return aciklama; } public void aciklamayiAyarla(String deger) { aciklama = deger; }
    public String durumuAl() { return durum; } public void durumuAyarla(String deger) { durum = deger; }
    public String cozumNotunuAl() { return cozumNotu; } public void cozumNotunuAyarla(String deger) { cozumNotu = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
    public Instant guncellenmeZamaniniAl() { return guncellenmeZamani; } public void guncellenmeZamaniniAyarla(Instant deger) { guncellenmeZamani = deger; }
}






