package com.queueflow.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** Local demonstration workspace using the fictional customer seeded by Flyway. */
@Controller
public class IsletmeTakvimiController {
    private static final UUID MUSTERI = UUID.fromString("10000000-0000-0000-0000-000000000001");
    private final RandevuIslemleri islemler;
    private final Clock clock;
    public IsletmeTakvimiController(RandevuIslemleri islemler, Clock clock) {
        this.islemler = islemler; this.clock = clock;
    }
    public record Saat(String deger, String etiket) {}
    public record Satir(UUID id, String baslik, String zaman, String durum) {}
    @GetMapping("/business-calendar")
    public String ekran(@RequestParam(required=false) UUID isletme,
                        @RequestParam(required=false) UUID hizmet,
                        @RequestParam(required=false) UUID calisan,
                        @RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate gun,
                        @RequestParam(required=false) UUID tasima,
                        @RequestParam(required=false) @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) LocalDate tasimaGun,
                        Model model) {
        var businesses = islemler.isletmeler();
        var b = businesses.stream().filter(x -> x.id().equals(isletme)).findFirst()
            .orElseGet(() -> businesses.stream().findFirst().orElse(null));
        model.addAttribute("isletmeler",businesses);
        model.addAttribute("kayitlar",islemler.listele(MUSTERI).stream().map(r ->
            new Satir(r.id(),r.isletme()+" · "+r.hizmet()+" · "+r.calisan(),
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.of(r.bolge())).format(r.baslangic()),r.durum())).toList());
        if (tasima != null) {
            LocalDate tarih = tasimaGun == null ? LocalDate.now(clock.withZone(ZoneId.of("Europe/Istanbul"))).plusDays(1) : tasimaGun;
            model.addAttribute("tasima",tasima);
            model.addAttribute("tasimaGun",tarih);
            model.addAttribute("tasimaSaatleri",islemler.yenidenPlanlamaSaatleri(MUSTERI,tasima,tarih));
        }
        if (b == null) return "business-calendar";
        var services = islemler.hizmetler(b.id());
        var employees = islemler.calisanlar(b.id());
        var s = services.stream().filter(x -> x.id().equals(hizmet)).findFirst().orElseGet(() -> services.stream().findFirst().orElse(null));
        var e = employees.stream().filter(x -> x.id().equals(calisan)).findFirst().orElseGet(() -> employees.stream().findFirst().orElse(null));
        ZoneId zone = ZoneId.of(b.bolge());
        LocalDate date = gun == null ? LocalDate.now(clock.withZone(zone)).plusDays(1) : gun;
        List<Instant> available = s == null || e == null ? List.of() : islemler.musait(s.id(),e.id(),date);
        // When opening the page, show the next available day if tomorrow is closed.
        // Keep an explicitly selected date unchanged.
        if (gun == null && s != null && e != null) {
            for (int i = 0; available.isEmpty() && i < 13; i++) {
                date = date.plusDays(1);
                available = islemler.musait(s.id(),e.id(),date);
            }
        }
        model.addAttribute("isletme",b); model.addAttribute("hizmetler",services);
        model.addAttribute("calisanlar",employees); model.addAttribute("hizmet",s);
        model.addAttribute("calisan",e); model.addAttribute("gun",date);
        model.addAttribute("saatler",available.stream().map(t -> new Saat(t.toString(),
                DateTimeFormatter.ofPattern("HH:mm").withZone(zone).format(t))).toList());
        return "business-calendar";
    }
    @PostMapping("/business-calendar/book")
    public String ayir(@RequestParam UUID hizmet, @RequestParam UUID calisan,
                       @RequestParam String baslangic, @RequestParam(required=false) String not,
                       RedirectAttributes mesaj) {
        try {
            islemler.olustur(MUSTERI,hizmet,calisan,Instant.parse(baslangic),not);
            mesaj.addFlashAttribute("mesaj","Randevu oluşturuldu.");
        } catch (IllegalArgumentException | DateTimeException e) {
            mesaj.addFlashAttribute("mesaj","Randevu oluşturulamadı. Uygun bir saat seçin.");
        }
        return "redirect:/business-calendar";
    }
    @PostMapping("/business-calendar/{id}/status")
    public String durum(@PathVariable UUID id, @RequestParam String hedef, RedirectAttributes mesaj) {
        try { islemler.degistir(MUSTERI,id,hedef); mesaj.addFlashAttribute("mesaj","Randevu güncellendi."); }
        catch (IllegalArgumentException e) { mesaj.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar";
    }
    @PostMapping("/business-calendar/{id}/reschedule")
    public String yeniden(@PathVariable UUID id, @RequestParam String baslangic, RedirectAttributes mesaj) {
        try {
            islemler.yenidenPlanla(MUSTERI,id,Instant.parse(baslangic));
            mesaj.addFlashAttribute("mesaj","Randevu yeniden planlandı.");
        } catch (IllegalArgumentException | DateTimeException e) {
            mesaj.addFlashAttribute("mesaj","Randevu yeniden planlanamadı.");
        }
        return "redirect:/business-calendar";
    }
    @PostMapping("/business-calendar/{id}/review")
    public String yorum(@PathVariable UUID id, @RequestParam int puan,
                        @RequestParam(required=false) String yorum, RedirectAttributes mesaj) {
        try { islemler.degerlendir(MUSTERI,id,puan,yorum); mesaj.addFlashAttribute("mesaj","Değerlendirme kaydedildi."); }
        catch (IllegalArgumentException e) { mesaj.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar";
    }
}
