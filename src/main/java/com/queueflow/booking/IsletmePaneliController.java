package com.queueflow.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@Controller
@RequestMapping("/business-calendar")
public class IsletmePaneliController {
    private static final Set<UUID> ORNEK_ISLETMELER=Set.of(
        UUID.fromString("20000000-0000-0000-0000-000000000001"),
        UUID.fromString("20000000-0000-0000-0000-000000000002"),
        UUID.fromString("20000000-0000-0000-0000-000000000003"),
        UUID.fromString("20000000-0000-0000-0000-000000000004"),
        UUID.fromString("20000000-0000-0000-0000-000000000005"),
        UUID.fromString("20000000-0000-0000-0000-000000000006"),
        UUID.fromString("20000000-0000-0000-0000-000000000007"),
        UUID.fromString("20000000-0000-0000-0000-000000000008"));
    private static final UUID ORNEK_MUSTERI=UUID.fromString("10000000-0000-0000-0000-000000000001");
    private final IsletmePaneliServisi servis;
    private final MusteriIslemleri musteriler;
    private final Clock clock;
    public IsletmePaneliController(IsletmePaneliServisi servis, MusteriIslemleri musteriler, Clock clock) {
        this.servis=servis; this.musteriler=musteriler; this.clock=clock;
    }
    private List<IsletmePaneliServisi.Isletme> ornekler() {
        return servis.isletmeler("").stream().filter(b->ORNEK_ISLETMELER.contains(b.id())).toList();
    }
    @GetMapping("/workspace")
    public String panel(@RequestParam(required=false) UUID isletme,
                        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate gun,
                        @RequestParam(defaultValue="agenda") String sekme, Model model) {
        var businesses=ornekler();
        var b=businesses.stream().filter(x->x.id().equals(isletme)).findFirst().orElse(businesses.isEmpty()?null:businesses.get(0));
        model.addAttribute("businesses",businesses);
        model.addAttribute("tabs",List.of("agenda","services","team","hours","profile"));
        model.addAttribute("business",b);
        model.addAttribute("section",Set.of("agenda","services","team","hours","profile").contains(sekme)?sekme:"agenda");
        if (b!=null) {
            LocalDate date=gun==null?LocalDate.now(clock.withZone(ZoneId.of(b.bolge()))):gun;
            var agenda=servis.ajanda(b,date);
            model.addAttribute("date",date); model.addAttribute("agenda",agenda);
            model.addAttribute("confirmed",agenda.stream().filter(x->x.durum().equals("CONFIRMED")).count());
            model.addAttribute("completed",agenda.stream().filter(x->x.durum().equals("COMPLETED")).count());
            model.addAttribute("services",servis.hizmetler(b.id()));
            model.addAttribute("businessProfile",servis.profil(b.id()));
            model.addAttribute("team",servis.ekip(b.id()));
            model.addAttribute("leaves",servis.izinler(b));
            var hours=servis.mesai(b.id());
            var days=new ArrayList<GunMesai>();
            for (int i=1;i<=7;i++) {
                final int day=i;
                var matches=hours.stream().filter(h->h.gun()==day).toList();
                var h=matches.isEmpty()?new IsletmePaneliServisi.Mesai(i,"09:00","17:00",false):matches.get(0);
                days.add(new GunMesai(i,DayOfWeek.of(i).getDisplayName(java.time.format.TextStyle.FULL,Locale.forLanguageTag("tr")),h,matches.size()>1));
            }
            model.addAttribute("hours",days);
        }
        return "workspace";
    }
    public record GunMesai(int gun, String ad, IsletmePaneliServisi.Mesai mesai, boolean coklu) {}
    @GetMapping("/explore")
    public String kesfet(@RequestParam(defaultValue="") String q, Model model) {
        var businesses=servis.isletmeler(q.trim());
        var cards=businesses.stream().map(b->new DirectoryCard(b,servis.hizmetler(b.id()).stream()
            .filter(IsletmePaneliServisi.Hizmet::etkin).toList())).toList();
        model.addAttribute("cards",cards); model.addAttribute("query",q);
        return "explore";
    }
    public record DirectoryCard(IsletmePaneliServisi.Isletme business, List<IsletmePaneliServisi.Hizmet> services) {}
    @GetMapping("/notifications")
    public String bildirimler(Model model) {
        model.addAttribute("notifications",musteriler.bildirimler(ORNEK_MUSTERI));
        return "notifications";
    }
    private void ornekIsletme(UUID id) {
        if (id==null || !ORNEK_ISLETMELER.contains(id)) throw new IllegalArgumentException("Örnek işletme bulunamadı.");
    }
    private IsletmePaneliServisi.Isletme isletmeBul(UUID id) {
        return ornekler().stream().filter(b->b.id().equals(id)).findFirst()
            .orElseThrow(()->new IllegalArgumentException("İşletme bulunamadı."));
    }
    private String sonuc(UUID id,String section,RedirectAttributes flash,Runnable action) {
        try { ornekIsletme(id); action.run(); flash.addFlashAttribute("panelMesaj","Değişiklik kaydedildi."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("panelMesaj",e.getMessage()); }
        return "redirect:/business-calendar/workspace?isletme="+id+"&sekme="+section;
    }
    @PostMapping("/workspace/services")
    public String hizmet(@RequestParam UUID isletme,@RequestParam String ad,@RequestParam int dakika,
                         @RequestParam BigDecimal fiyat,@RequestParam(required=false) String aciklama,RedirectAttributes flash) {
        return sonuc(isletme,"services",flash,()->servis.hizmetEkle(isletme,ad,dakika,fiyat,aciklama));
    }
    @PostMapping("/workspace/services/{id}")
    public String hizmetDurum(@PathVariable UUID id,@RequestParam UUID isletme,@RequestParam boolean etkin,RedirectAttributes flash) {
        return sonuc(isletme,"services",flash,()->servis.hizmetDurumu(isletme,id,etkin));
    }
    @PostMapping("/workspace/services/{id}/edit")
    public String hizmetDuzenle(@PathVariable UUID id,@RequestParam UUID isletme,@RequestParam String ad,
                                @RequestParam int dakika,@RequestParam BigDecimal fiyat,
                                @RequestParam(required=false) String aciklama,RedirectAttributes flash) {
        return sonuc(isletme,"services",flash,()->servis.hizmetKaydet(isletme,id,ad,dakika,fiyat,aciklama));
    }
    @PostMapping("/workspace/team/{id}")
    public String ekipDuzenle(@PathVariable UUID id,@RequestParam UUID isletme,@RequestParam String unvan,
                             @RequestParam(defaultValue="false") boolean etkin,RedirectAttributes flash) {
        return sonuc(isletme,"team",flash,()->servis.ekipKaydet(isletme,id,unvan,etkin));
    }
    @PostMapping("/workspace/profile")
    public String isletmeProfili(@RequestParam UUID isletme,@RequestParam String ad,@RequestParam String adres,
                                @RequestParam(required=false) String aciklama,@RequestParam(required=false) String telefon,
                                RedirectAttributes flash) {
        return sonuc(isletme,"profile",flash,()->servis.profilKaydet(isletme,ad,aciklama,adres,telefon));
    }
    @PostMapping("/workspace/hours")
    public String saat(@RequestParam UUID isletme,@RequestParam int gun,
                       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime acilis,
                       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime kapanis,
                       @RequestParam(defaultValue="false") boolean etkin,RedirectAttributes flash) {
        return sonuc(isletme,"hours",flash,()->servis.mesaiKaydet(isletme,gun,acilis,kapanis,etkin));
    }
    @PostMapping("/workspace/leaves")
    public String izin(@RequestParam UUID isletme,@RequestParam UUID calisan,
                       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime baslangic,
                       @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime bitis,
                       @RequestParam(required=false) String neden,RedirectAttributes flash) {
        return sonuc(isletme,"team",flash,()->servis.izinEkle(isletmeBul(isletme),calisan,baslangic,bitis,neden));
    }
    @PostMapping("/workspace/leaves/{id}")
    public String izinKaldir(@PathVariable UUID id,@RequestParam UUID isletme,RedirectAttributes flash) {
        return sonuc(isletme,"team",flash,()->servis.izinKaldir(isletme,id));
    }
    @PostMapping("/workspace/complete/{id}")
    public String tamamla(@PathVariable UUID id,@RequestParam UUID isletme,RedirectAttributes flash) {
        return sonuc(isletme,"agenda",flash,()->servis.tamamla(isletme,id));
    }
}
