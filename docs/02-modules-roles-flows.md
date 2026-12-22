# 2. Modüller, Roller ve Ekran Akışları

## Modül amaçları

| Modül | Amaç / temel sorumluluk |
|---|---|
| Authentication | Kimlik doğrulama, oturum açma/kapama, parola güvenli saklama |
| Authorization | Rol, işletme üyeliği ve kaynak sahipliğine göre erişim kontrolü |
| User Management | Profil ve yönetici kullanıcı yaşam döngüsü |
| Business Management | İşletme profili ve yayınlanma durumu |
| Business Categories | İşletme keşif taksonomisi |
| Employee Management | İşletme çalışan üyeliği ve atama ilişkisi |
| Service Management | Sunulan hizmet, süre, fiyat ve etkinlik durumu |
| Working Hours | Haftalık işletme müsaitlik aralıkları |
| Employee Leaves | Çalışan için zaman aralığı bloklama |
| Appointment Management | Müsaitlik, rezervasyon ve durum yaşam döngüsü |
| Appointment Status History | Değiştirilemez durum olayları ve aktör izi |
| Notifications | Kullanıcıya olay bildirimi ve okundu durumu |
| Reviews | Tamamlanmış randevuya bağlı müşteri değerlendirmesi |
| Complaints | Şikâyet kaydı, inceleme ve çözüm durumu |
| Audit Logs | Hassas yönetim değişikliklerinin denetlenebilir kaydı |
| Admin Dashboard | Sistem yöneticisinin özet ve operasyonel görünümü |

## CRUD ve rol yetkileri

**C/R/U/D:** oluşturma/okuma/güncelleme/silme. “Sahip” kapsamı yalnız kendi kaynağıdır. Silme yerine pasifleştirme/soft delete tercih önerisidir; bu karar kesin değilse fiziksel silme API'si açılmamalıdır. `—` izin yoktur. Randevu ve geçmiş gibi kayıtların CRUD'ı yaşam döngüsü eylemlerine ayrılmıştır.

| Kaynak | CUSTOMER | BUSINESS_OWNER | EMPLOYEE | SYSTEM_ADMIN |
|---|---|---|---|---|
| Profil | C: kayıt; R/U: kendi; D: — | R/U: kendi | R/U: kendi | C/R/U: tümü; D: — |
| İşletme | R: yayınlanan | C/R/U: kendi; D: pasifleştir önerisi | R: atandığı | C/R/U: tümü; D: pasifleştir |
| Kategori | R | R | R | C/R/U; D: kullanım yoksa |
| Çalışan üyeliği | R: yayınlanan | C/R/U: kendi işletmesi | R: kendi ataması | C/R/U: tümü |
| Hizmet | R: etkin | C/R/U: kendi işletmesi | R: atanmış işletme | C/R/U: tümü |
| Çalışma saatleri | R: keşifte | C/R/U: kendi işletmesi | R: atanmış işletme | C/R/U: tümü |
| İzin | — | C/R/U: kendi çalışanları | C/R: kendi; U: talep geri çekme önerisi | C/R/U: tümü |
| Randevu | C; R/U-iptal: kendi | R/U-durum: kendi işletme | R/U-durum: kendisine atanmış | R/U: tümü, müdahale audit'li |
| Durum geçmişi | R: kendi randevusu | R: kendi işletme | R: atanan | R: tümü; ekleme yalnız sistem |
| Bildirim | R/U-okundu: kendi | R/U-okundu: kendi | R/U-okundu: kendi | R: denetim amaçlı öneri |
| Yorum | C/R/U/D: kendi ve uygun kayıt (U/D politikası karara bağlı) | R: kendi işletmesi | R: ilgili işletme | R/U-moderasyon: tümü |
| Şikâyet | C/R: kendi; U: ek bilgi önerisi | C/R: kendi işletme | C/R: kendi bağlamı | R/U-durum: tümü |
| Audit log | — | — | — | R; kayıt oluşturma yalnız sistem |
| Dashboard | — | R: kendi işletme özeti önerisi | — | R: sistem |

Tablodaki ek öneriler henüz onaylı gereksinim değildir. İşletme sahibi rolü hesap başına tek işletme mi, birden fazla mı olabilir sorusu açık karardır.

## Ekranlar

- Ortak: kayıt, giriş, profil, erişim reddi/hata, bildirim merkezi.
- Müşteri: işletme/kategori keşfi, işletme ayrıntısı, hizmet ve çalışan seçimi, müsaitlik takvimi, rezervasyon onayı, randevularım/ayrıntı/geçmiş, yorum formu, şikâyet formu.
- İşletme sahibi: panel, profil düzenleme, hizmet listesi/formu, çalışan listesi/formu, haftalık saatler, izin takvimi, randevu gelen kutusu/ayrıntısı.
- Çalışan: atanmış randevular, randevu ayrıntısı/durum güncelleme, izin talebi görünümü.
- Sistem yöneticisi: özet dashboard, kullanıcılar, işletmeler/kategoriler, şikâyet kuyruğu, audit arama.

## Temel ekran akışları

1. **Rezervasyon:** giriş → kategori/işletme → hizmet → çalışan (veya tercih yoksa açık karar) → uygun tarih/saat → özet → POST rezervasyon → başarı ve durum.
2. **İşletme randevusu:** giriş → işletme paneli → bekleyen randevu → ayrıntı → kabul/ret → yeni durum ve geçmiş.
3. **Müşteri iptali:** randevularım → ayrıntı → iptal → sunucu yetki/durum kontrolü → iptal geçmişi → saat yeniden müsait.
4. **Yorum:** tamamlanan randevu → yorum formu → sunucu uygunluk kontrolü → kayıt.
5. **Şikâyet işleme:** şikâyet kuyruğu → ayrıntı → yanıt/durum değişikliği → audit kaydı.
