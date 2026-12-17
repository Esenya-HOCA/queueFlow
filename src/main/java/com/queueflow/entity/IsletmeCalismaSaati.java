package com.queueflow.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "business_working_hours")
public class IsletmeCalismaSaati extends TemelVarlik {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "business_id", nullable = false) private Isletme isletme;
    @Column(name = "day_of_week", nullable = false) private short haftaninGunu;
    @Column(name = "opens_at", nullable = false) private LocalTime acilisSaati;
    @Column(name = "closes_at", nullable = false) private LocalTime kapanisSaati;
    @Column(name = "active", nullable = false) private boolean aktif = true;
    protected IsletmeCalismaSaati() { }
    public IsletmeCalismaSaati(UUID kimlik) { super(kimlik); }
    public Isletme isletmeyiAl() { return isletme; } public void isletmeyiAyarla(Isletme deger) { isletme = deger; }
    public short haftaninGununuAl() { return haftaninGunu; } public void haftaninGununuAyarla(short deger) { haftaninGunu = deger; }
    public LocalTime acilisSaatiniAl() { return acilisSaati; } public void acilisSaatiniAyarla(LocalTime deger) { acilisSaati = deger; }
    public LocalTime kapanisSaatiniAl() { return kapanisSaati; } public void kapanisSaatiniAyarla(LocalTime deger) { kapanisSaati = deger; }
    public boolean aktifMi() { return aktif; } public void etkinligiAyarla(boolean deger) { aktif = deger; }
}






