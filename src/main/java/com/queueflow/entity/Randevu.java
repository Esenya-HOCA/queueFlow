package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appointments", indexes = @Index(name = "ix_appointments_employee_period", columnList = "employee_id, starts_at, ends_at"))
public class Randevu extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "customer_id", nullable = false) private Kullanici musteri;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "employee_id", nullable = false) private IsletmeCalisani calisan;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "service_id", nullable = false) private Hizmet hizmet;
    @Column(name = "starts_at", nullable = false) private Instant baslangicZamani;
    @Column(name = "ends_at", nullable = false) private Instant bitisZamani;
    @Column(name = "status", nullable = false, length = 30) private String durum;
    @Column(name = "customer_note", columnDefinition = "text") private String musteriNotu;
    @Column(name = "cancellation_reason", columnDefinition = "text") private String iptalNedeni;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    @Column(name = "updated_at", nullable = false) private Instant guncellenmeZamani;
    protected Randevu() { }
    public Randevu(UUID kimlik) { super(kimlik); }
    public Kullanici musteriyiAl() { return musteri; } public void musteriyiAyarla(Kullanici deger) { musteri = deger; }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public IsletmeCalisani calisaniAl() { return calisan; } public void calisaniAyarla(IsletmeCalisani deger) { calisan = deger; }
    public Hizmet hizmetiAl() { return hizmet; } public void hizmetiAyarla(Hizmet deger) { hizmet = deger; }
    public Instant baslangicZamaniniAl() { return baslangicZamani; } public void baslangicZamaniniAyarla(Instant deger) { baslangicZamani = deger; }
    public Instant bitisZamaniniAl() { return bitisZamani; } public void bitisZamaniniAyarla(Instant deger) { bitisZamani = deger; }
    public String durumuAl() { return durum; } public void durumuAyarla(String deger) { durum = deger; }
    public String musteriNotunuAl() { return musteriNotu; } public void musteriNotunuAyarla(String deger) { musteriNotu = deger; }
    public String iptalNedeniniAl() { return iptalNedeni; } public void iptalNedeniniAyarla(String deger) { iptalNedeni = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
    public Instant guncellenmeZamaniniAl() { return guncellenmeZamani; } public void guncellenmeZamaniniAyarla(Instant deger) { guncellenmeZamani = deger; }
}






