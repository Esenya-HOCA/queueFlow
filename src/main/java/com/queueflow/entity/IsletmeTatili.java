package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "business_holidays")
public class IsletmeTatili extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @Column(name = "starts_at", nullable = false) private Instant baslangicZamani;
    @Column(name = "ends_at", nullable = false) private Instant bitisZamani;
    @Column(name = "label", length = 160) private String etiket;
    protected IsletmeTatili() { }
    public IsletmeTatili(UUID kimlik) { super(kimlik); }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public Instant baslangicZamaniniAl() { return baslangicZamani; } public void baslangicZamaniniAyarla(Instant deger) { baslangicZamani = deger; }
    public Instant bitisZamaniniAl() { return bitisZamani; } public void bitisZamaniniAyarla(Instant deger) { bitisZamani = deger; }
    public String etiketiAl() { return etiket; } public void etiketiAyarla(String deger) { etiket = deger; }
}






