package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class DenetimKaydi extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "actor_user_id") private Kullanici islemiYapan;
    @Column(name = "action", nullable = false, length = 100) private String eylem;
    @Column(name = "entity_type", nullable = false, length = 100) private String varlikTuru;
    @Column(name = "entity_id") private UUID varlikKimligi;
    @Column(name = "occurred_at", nullable = false) private Instant gerceklesmeZamani;
    @Column(name = "details", columnDefinition = "jsonb") private String ayrintilar;
    @Column(name = "request_id", length = 100) private String istekKimligi;
    protected DenetimKaydi() { }
    public DenetimKaydi(UUID kimlik) { super(kimlik); }
    public Kullanici islemiYapaniAl() { return islemiYapan; } public void islemiYapaniAyarla(Kullanici deger) { islemiYapan = deger; }
    public String eylemiAl() { return eylem; } public void eylemiAyarla(String deger) { eylem = deger; }
    public String varlikTurunuAl() { return varlikTuru; } public void varlikTurunuAyarla(String deger) { varlikTuru = deger; }
    public UUID varlikKimliginiAl() { return varlikKimligi; } public void varlikKimliginiAyarla(UUID deger) { varlikKimligi = deger; }
    public Instant gerceklesmeZamaniniAl() { return gerceklesmeZamani; } public void gerceklesmeZamaniniAyarla(Instant deger) { gerceklesmeZamani = deger; }
    public String ayrintilariAl() { return ayrintilar; } public void ayrintilariAyarla(String deger) { ayrintilar = deger; }
    public String istekKimliginiAl() { return istekKimligi; } public void istekKimliginiAyarla(String deger) { istekKimligi = deger; }
}






