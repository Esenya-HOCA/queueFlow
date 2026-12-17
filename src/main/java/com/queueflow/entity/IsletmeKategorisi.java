package com.queueflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "business_categories")
public class IsletmeKategorisi extends TemelVarlik {
    @Column(name = "name", nullable = false, length = 120) private String ad;
    @Column(name = "slug", nullable = false, unique = true, length = 140) private String slug;
    @Column(name = "description", columnDefinition = "text") private String aciklama;
    @Column(name = "active", nullable = false) private boolean aktif = true;
    protected IsletmeKategorisi() { }
    public IsletmeKategorisi(UUID kimlik) { super(kimlik); }
    public String adiAl() { return ad; } public void adiAyarla(String ad) { this.ad = ad; }
    public String kisaAdiAl() { return slug; } public void kisaAdiAyarla(String slug) { this.slug = slug; }
    public String aciklamayiAl() { return aciklama; } public void aciklamayiAyarla(String deger) { aciklama = deger; }
    public boolean aktifMi() { return aktif; } public void etkinligiAyarla(boolean aktif) { this.aktif = aktif; }
}






