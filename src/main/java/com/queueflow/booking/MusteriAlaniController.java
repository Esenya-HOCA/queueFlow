package com.queueflow.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

/** Local customer workspace using the seeded example customer. */
@Controller
@RequestMapping("/business-calendar")
public class MusteriAlaniController {
    static final UUID MUSTERI=UUID.fromString("10000000-0000-0000-0000-000000000001");
    private final MusteriIslemleri musteriler;
    private final RandevuIslemleri randevular;
    public MusteriAlaniController(MusteriIslemleri musteriler,RandevuIslemleri randevular) {
        this.musteriler=musteriler; this.randevular=randevular;
    }
    @GetMapping("/profile")
    public String profil(Model model) {
        model.addAttribute("profile",musteriler.profil(MUSTERI)); return "profile";
    }
    @PostMapping("/profile")
    public String profilKaydet(@RequestParam String ad,@RequestParam String soyad,
                               @RequestParam(required=false) String telefon,RedirectAttributes flash) {
        try { musteriler.profilKaydet(MUSTERI,ad,soyad,telefon); flash.addFlashAttribute("mesaj","Profil kaydedildi."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar/profile";
    }
    @GetMapping("/complaints")
    public String sikayetler(Model model) {
        model.addAttribute("complaints",musteriler.sikayetler(MUSTERI));
        model.addAttribute("bookings",randevular.listele(MUSTERI)); return "complaints";
    }
    @PostMapping("/complaints")
    public String sikayetEkle(@RequestParam String konu,@RequestParam String aciklama,
                              @RequestParam(required=false) UUID randevu,RedirectAttributes flash) {
        try { musteriler.sikayetEkle(MUSTERI,konu,aciklama,randevu); flash.addFlashAttribute("mesaj","Şikâyet kaydedildi."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar/complaints";
    }
    @PostMapping("/notifications/{id}/read")
    public String okundu(@PathVariable UUID id,RedirectAttributes flash) {
        try { musteriler.okundu(MUSTERI,id); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar/notifications";
    }
    @GetMapping("/history/{id}")
    public String gecmis(@PathVariable UUID id,Model model) {
        model.addAttribute("history",randevular.gecmis(MUSTERI,id)); return "history";
    }
}
