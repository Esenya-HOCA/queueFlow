# 5. Mimari ve Test Stratejisi

## Katmanlı mimari

- `controller`: REST ve MVC controller, HTTP bağlama ve yanıtlar.
- `service`: kullanım senaryoları, transaction sınırı ve iş kuralları.
- `repository`: Spring Data JPA sorguları.
- `entity`: kalıcılık modeli; dış DTO olarak kullanılmaz.
- `dto`: istek/yanıt modelleri ve doğrulama anotasyonları.
- `mapper`: Entity/DTO dönüşümleri.
- `security`: Security config, principal, rol ve kaynak yetkilendirmesi.
- `exception`: domain exception, global handler, hata sözleşmesi.
- `config`: uygulama, MVC, veri ve saat yapılandırmaları.

Modüller arası etkileşim servis API'leriyle yapılır. Entity doğrudan JSON'a serialize edilmez. Randevu oluşturma/durum geçişi transaction içinde appointment, history, notification ve audit kaydını tutarlı biçimde yazar. Temel teslimde uygulama içi bildirim kaydı yeterlidir.

## Kritik rezervasyon algoritması

1. Müşteri principal'ı kullanılır; müşteri ID'si istek gövdesinden kabul edilmez.
2. Hizmet, işletme ve çalışan ilişkileri/etkinliği doğrulanır; bitiş hizmet süresinden türetilir.
3. `startsAt > now`, işletmenin timezone'undaki haftalık saat ve varsa kapalı günler kontrol edilir.
4. Çalışan izin aralığı ve aktif randevu aralığıyla kesişim aranır.
5. Transaction içinde rezervasyon yazılır; PostgreSQL çakışma kısıtı eşzamanlı yarışı engeller. İhlal `409 SLOT_UNAVAILABLE` olur.
6. İlk durum/geçmiş aynı transaction'da yazılır; uygulama içi bildirim üretilir.

Kapalı gün tablosu ve aktif durum kümesi öneridir; ürün kararı gerektirir. `[start,end)` aralık önerisi, sınırda bitiş-başlangıç randevularını çakışmasız sayar.

## Test stratejisi

Bu dosya stratejidir; tasarım görevinde test çalıştırılmamıştır. Gereksinim tablosundaki FR satırları test kapsamıyla eşleştirilmiştir.

### Unit — JUnit 5 + Mockito

Servis iş kuralları: geçmiş zaman, çalışma saati dışı, izin kesişimi, çakışma sonucu, geçersiz durum geçişi. Yetkilendirme: müşteri/işletme/çalışan sahiplik eşleşmeleri ve çapraz kaynak reddi. Yorum koşulu, bildirim kararı, mapper ve validator davranışı. Saf domain davranışında gerçek nesneler, dış sınırlarda mock ve zamana duyarlı kurallarda enjekte `Clock` kullanımı.

### Integration — Spring Boot Test

Repository ilişkileri, unique/check/FK constraint ve sorgu filtreleri. Spring Security endpointlerinde anonim, yanlış rol, aynı sahip ve başka sahip vakaları. PostgreSQL uyumlu veritabanında randevu transaction'ı, history ve rollback. Eşzamanlı aynı çalışana aynı slot rezervasyonunda bir başarılı kayıt ve bir çakışma. Testcontainers kullanımı CI Docker erişimi ve süre bütçesi kararına bağlı; alternatif CI PostgreSQL service container'dır.

### E2E — Selenium

- Müşteri giriş → keşif → randevu → kendi randevusunu görme/iptal.
- İşletme sahibi hizmet/saat yönetimi → randevu kabulü.
- Çalışanın başkasına atanmış randevu URL'sine erişememesi.
- Tamamlanmamış randevuda yorumun engellenmesi.
- Bootstrap form doğrulama, hata ve boş durumları.

Deterministik fixture ve izole test verisi; sabit bekleme yerine koşullu wait kullanılır. Erişim kontrolü yalnız E2E'ye bırakılmaz. BR izleri karar dosyasında belirtilmiştir; NFR doğrulamaları da aynı dosyadadır.
