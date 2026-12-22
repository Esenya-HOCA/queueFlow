package com.queueflow.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "services")
public class Hizmet extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @Column(name = "name", nullable = false, length = 160) private String ad;
    @Column(name = "description", columnDefinition = "text") private String aciklama;
    @Column(name = "duration_minutes", nullable = false) private int sureDakika;
    @Column(name = "price", nullable = false, precision = 12, scale = 2) private BigDecimal ucret;
    @org.hibernate.annotations.JdbcTypeCode(java.sql.Types.CHAR)
    @Column(name = "currency", nullable = false, length = 3) private String paraBirimi;
    @Column(name = "active", nullable = false) private boolean aktif = true;
    protected Hizmet() { }
    public Hizmet(UUID kimlik) { super(kimlik); }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public String adiAl() { return ad; } public void adiAyarla(String deger) { ad = deger; }
    public String aciklamayiAl() { return aciklama; } public void aciklamayiAyarla(String deger) { aciklama = deger; }
    public int sureDakikayiAl() { return sureDakika; } public void sureDakikayiAyarla(int deger) { sureDakika = deger; }
    public BigDecimal ucretiAl() { return ucret; } public void ucretiAyarla(BigDecimal deger) { ucret = deger; }
    public String paraBiriminiAl() { return paraBirimi; } public void paraBiriminiAyarla(String deger) { paraBirimi = deger; }
    public boolean aktifMi() { return aktif; } public void etkinligiAyarla(boolean deger) { aktif = deger; }
}






