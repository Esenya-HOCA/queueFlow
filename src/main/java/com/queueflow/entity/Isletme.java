package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "businesses")
public class Isletme extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "owner_id", nullable = false) private Kullanici sahip;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "category_id", nullable = false) private IsletmeKategorisi kategori;
    @Column(name = "name", nullable = false, length = 180) private String ad;
    @Column(name = "description", columnDefinition = "text") private String aciklama;
    @Column(name = "address", nullable = false, columnDefinition = "text") private String adres;
    @Column(name = "timezone", nullable = false, length = 80) private String saatDilimi;
    @Column(name = "phone", length = 40) private String telefon;
    @Column(name = "status", nullable = false, length = 30) private String durum;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    protected Isletme() { }
    public Isletme(UUID kimlik) { super(kimlik); }
    public Kullanici sahibiniAl() { return sahip; } public void sahibiniAyarla(Kullanici deger) { sahip = deger; }
    public IsletmeKategorisi kategoriyiAl() { return kategori; } public void kategoriyiAyarla(IsletmeKategorisi deger) { kategori = deger; }
    public String adiAl() { return ad; } public void adiAyarla(String deger) { ad = deger; }
    public String aciklamayiAl() { return aciklama; } public void aciklamayiAyarla(String deger) { aciklama = deger; }
    public String adresiAl() { return adres; } public void adresiAyarla(String deger) { adres = deger; }
    public String saatDiliminiAl() { return saatDilimi; } public void saatDiliminiAyarla(String deger) { saatDilimi = deger; }
    public String telefonuAl() { return telefon; } public void telefonuAyarla(String deger) { telefon = deger; }
    public String durumuAl() { return durum; } public void durumuAyarla(String deger) { durum = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
}






