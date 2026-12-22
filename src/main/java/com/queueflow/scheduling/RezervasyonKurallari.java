package com.queueflow.scheduling;

import java.time.*;
import java.util.List;

/** Rules for a single employee's appointment calendar. Intervals are half-open. */
public final class RezervasyonKurallari {
    public record Aralik(Instant baslangic, Instant bitis) {
        public boolean kesisir(Aralik diger) {
            return baslangic.isBefore(diger.bitis) && diger.baslangic.isBefore(bitis);
        }
    }
    public record Mesai(DayOfWeek gun, LocalTime acilis, LocalTime kapanis) {}

    public static String kontrol(Instant simdi, Instant baslangic, int dakika, ZoneId bolge,
                                 List<Mesai> mesailer, List<Aralik> izinler, List<Aralik> dolu) {
        if (baslangic == null || dakika <= 0 || !baslangic.isAfter(simdi)) return "GECERSIZ_ZAMAN";
        Instant bitis = baslangic.plus(Duration.ofMinutes(dakika));
        ZonedDateTime yerel = baslangic.atZone(bolge);
        ZonedDateTime son = bitis.atZone(bolge);
        boolean acik = yerel.toLocalDate().equals(son.toLocalDate()) && mesailer.stream().anyMatch(m ->
                m.gun() == yerel.getDayOfWeek() && !yerel.toLocalTime().isBefore(m.acilis())
                && !son.toLocalTime().isAfter(m.kapanis()));
        if (!acik) return "MESAI_DISI";
        Aralik istek = new Aralik(baslangic, bitis);
        if (izinler.stream().anyMatch(istek::kesisir)) return "IZIN";
        if (dolu.stream().anyMatch(istek::kesisir)) return "SAAT_DOLU";
        return "UYGUN";
    }
    private RezervasyonKurallari() {}
}
