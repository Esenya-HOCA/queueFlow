package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "business_employees", uniqueConstraints = @UniqueConstraint(name = "uq_business_employee", columnNames = {"business_id", "user_id"}))
public class IsletmeCalisani extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id", nullable = false) private Kullanici kullanici;
    @Column(name = "title", length = 120) private String unvan;
    @Column(name = "active", nullable = false) private boolean aktif = true;
    @Column(name = "joined_at", nullable = false) private Instant katilmaZamani;
    protected IsletmeCalisani() { }
    public IsletmeCalisani(UUID kimlik) { super(kimlik); }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public Kullanici kullaniciyiAl() { return kullanici; } public void kullaniciyiAyarla(Kullanici deger) { kullanici = deger; }
    public String unvaniAl() { return unvan; } public void unvaniAyarla(String deger) { unvan = deger; }
    public boolean aktifMi() { return aktif; } public void etkinligiAyarla(boolean deger) { aktif = deger; }
    public Instant katilmaZamaniniAl() { return katilmaZamani; } public void katilmaZamaniniAyarla(Instant deger) { katilmaZamani = deger; }
}






