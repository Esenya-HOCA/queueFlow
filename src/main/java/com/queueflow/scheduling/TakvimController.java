package com.queueflow.scheduling;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Controller
public class TakvimController {
    private final DemoTakvim takvim;
    private final DateTimeFormatter bicim = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        .withZone(ZoneId.of("Europe/Istanbul"));
    public TakvimController(DemoTakvim takvim) { this.takvim = takvim; }

    @GetMapping("/calendar")
    public String takvim(Model model) {
        model.addAttribute("oneriler", takvim.oneriler().stream()
            .map(t -> new Secenek(t.toString(), bicim.format(t))).toList());
        model.addAttribute("kayitlar", takvim.listele().stream()
            .map(k -> new Gorunum(k.id(), bicim.format(k.baslangic()), k.durum(), k.baslangic())).toList());
        return "calendar";
    }
    public record Secenek(String deger, String etiket) {}
    public record Gorunum(UUID id, String zaman, String durum, Instant baslangic) {}

    @PostMapping("/calendar/book")
    public String ayir(@RequestParam String baslangic, RedirectAttributes mesaj) {
        try {
            takvim.ayirt(Instant.parse(baslangic));
            mesaj.addFlashAttribute("mesaj", "Randevu oluşturuldu.");
        } catch (DateTimeException | IllegalArgumentException e) {
            mesaj.addFlashAttribute("mesaj", "Randevu oluşturulamadı. Uygun bir saat seçin.");
        } catch (DataIntegrityViolationException e) {
            mesaj.addFlashAttribute("mesaj", "Bu saat artık dolu.");
        }
        return "redirect:/calendar";
    }
    @PostMapping("/calendar/{id}/cancel")
    public String iptal(@PathVariable UUID id, RedirectAttributes mesaj) {
        try {
            takvim.iptal(id);
            mesaj.addFlashAttribute("mesaj", "Randevu iptal edildi.");
        } catch (IllegalArgumentException e) {
            mesaj.addFlashAttribute("mesaj", "Randevu bulunamadı.");
        }
        return "redirect:/calendar";
    }
}
