package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reviews")
public class Degerlendirme extends TemelVarlik {
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "appointment_id", nullable = false, unique = true) private Randevu randevu;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "customer_id", nullable = false) private Kullanici musteri;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @Column(name = "rating", nullable = false) private short puan;
    @Column(name = "comment", columnDefinition = "text") private String yorum;
    @Column(name = "moderation_status", nullable = false, length = 30) private String moderasyonDurumu;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    protected Degerlendirme() { }
    public Degerlendirme(UUID kimlik) { super(kimlik); }
    public Randevu randevuyuAl() { return randevu; } public void randevuyuAyarla(Randevu deger) { randevu = deger; }
    public Kullanici musteriyiAl() { return musteri; } public void musteriyiAyarla(Kullanici deger) { musteri = deger; }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public short puaniAl() { return puan; } public void puaniAyarla(short deger) { puan = deger; }
    public String yorumuAl() { return yorum; } public void yorumuAyarla(String deger) { yorum = deger; }
    public String moderasyonDurumunuAl() { return moderasyonDurumu; } public void moderasyonDurumunuAyarla(String deger) { moderasyonDurumu = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
}






