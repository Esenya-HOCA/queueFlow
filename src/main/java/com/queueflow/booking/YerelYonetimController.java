package com.queueflow.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.UUID;

/** Local demonstration of operational reporting and complaint handling. */
@Controller
@RequestMapping("/business-calendar/operations")
public class YerelYonetimController {
    private final MusteriIslemleri islemler;
    public YerelYonetimController(MusteriIslemleri islemler) { this.islemler=islemler; }
    @GetMapping
    public String ekran(Model model) {
        model.addAttribute("summary",islemler.ozet(MusteriAlaniController.MUSTERI));
        model.addAttribute("categories",islemler.kategoriler());
        model.addAttribute("complaints",islemler.sikayetler(MusteriAlaniController.MUSTERI));
        return "operations";
    }
    @PostMapping("/complaints/{id}")
    public String yanit(@PathVariable UUID id,@RequestParam String durum,@RequestParam String yanit,RedirectAttributes flash) {
        try { islemler.sikayetYanitla(MusteriAlaniController.MUSTERI,id,durum,yanit); flash.addFlashAttribute("mesaj","Yanıt kaydedildi."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar/operations";
    }
    @PostMapping("/categories")
    public String kategori(@RequestParam(required=false) UUID id,@RequestParam String ad,
                           @RequestParam(required=false) String aciklama,RedirectAttributes flash) {
        try { islemler.kategoriKaydet(id,ad,aciklama); flash.addFlashAttribute("mesaj","Kategori kaydedildi."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("mesaj",e.getMessage()); }
        return "redirect:/business-calendar/operations";
    }
}
