package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "employee_leaves")
public class CalisanIzni extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_employee_id", nullable = false) private IsletmeCalisani isletmeCalisani;
    @Column(name = "starts_at", nullable = false) private Instant baslangicZamani;
    @Column(name = "ends_at", nullable = false) private Instant bitisZamani;
    @Column(name = "status", nullable = false, length = 30) private String durum;
    @Column(name = "reason", columnDefinition = "text") private String neden;
    @Column(name = "created_at", nullable = false) private Instant olusturulmaZamani;
    protected CalisanIzni() { }
    public CalisanIzni(UUID kimlik) { super(kimlik); }
    public IsletmeCalisani isletmeCalisaniniAl() { return isletmeCalisani; } public void isletmeCalisaniniAyarla(IsletmeCalisani deger) { isletmeCalisani = deger; }
    public Instant baslangicZamaniniAl() { return baslangicZamani; } public void baslangicZamaniniAyarla(Instant deger) { baslangicZamani = deger; }
    public Instant bitisZamaniniAl() { return bitisZamani; } public void bitisZamaniniAyarla(Instant deger) { bitisZamani = deger; }
    public String durumuAl() { return durum; } public void durumuAyarla(String deger) { durum = deger; }
    public String nedeniAl() { return neden; } public void nedeniAyarla(String deger) { neden = deger; }
    public Instant olusturulmaZamaniniAl() { return olusturulmaZamani; } public void olusturulmaZamaniniAyarla(Instant deger) { olusturulmaZamani = deger; }
}






