package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appointment_status_history")
public class RandevuDurumGecmisi extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "appointment_id", nullable = false) private Randevu randevu;
    @Column(name = "from_status", length = 30) private String oncekiDurum;
    @Column(name = "to_status", nullable = false, length = 30) private String sonrakiDurum;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "actor_user_id") private Kullanici islemiYapan;
    @Column(name = "note", columnDefinition = "text") private String notMetni;
    @Column(name = "changed_at", nullable = false) private Instant degisimZamani;
    protected RandevuDurumGecmisi() { }
    public RandevuDurumGecmisi(UUID kimlik) { super(kimlik); }
    public Randevu randevuyuAl() { return randevu; } public void randevuyuAyarla(Randevu deger) { randevu = deger; }
    public String oncekiDurumuAl() { return oncekiDurum; } public void oncekiDurumuAyarla(String deger) { oncekiDurum = deger; }
    public String sonrakiDurumuAl() { return sonrakiDurum; } public void sonrakiDurumuAyarla(String deger) { sonrakiDurum = deger; }
    public Kullanici islemiYapaniAl() { return islemiYapan; } public void islemiYapaniAyarla(Kullanici deger) { islemiYapan = deger; }
    public String notuAl() { return notMetni; } public void notuAyarla(String deger) { notMetni = deger; }
    public Instant degisimZamaniniAl() { return degisimZamani; } public void degisimZamaniniAyarla(Instant deger) { degisimZamani = deger; }
}






