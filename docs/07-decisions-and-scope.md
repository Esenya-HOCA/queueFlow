# 7. Açık Kararlar ve Teslim Sınırı

## Eksik gereksinimler ve karar önerileri

Bunlar verilen bilgilerden çıkarılamaz; öneriler ürün kararı yerine geçmez.

| Konu | Belirsizlik | Karar önerisi / etkisi |
|---|---|---|
| Randevu durum makinesi | Başlangıç/son durum ve aktör geçişleri yok | PENDING → CONFIRMED/REJECTED/CANCELLED; CONFIRMED → COMPLETED/CANCELLED önerisi. Onaylanmalı. |
| Onay davranışı | Otomatik/manuel, bekleme süresi yok | PENDING + manuel yanıt önerisi; timeout ayrıca tanımlanmalı. |
| İptal | Taraflar, iptal penceresi, ceza bilinmiyor | Ücret/ceza varsaymayın; izin verilen taraf ve son zamanı kararlaştırın. |
| Slot seçimi | Başlangıç granülerliği yok | Hizmet süresi/takvimden üretme; adımı kararlaştırın. |
| Çalışan seçimi | Müşteri seçer mi, otomatik mi? | Temel sürümde müşteri seçimi önerisi; otomatik atama kapsam dışı. |
| İşletme saatleri | Tatil/gece vardiyası/istisna yok | Haftalık tek aralık/gün; istisna takvimi sonraki faz. |
| İzin | Onay ve geri çekme akışı yok | İşletme sahibinin yönetmesi veya çalışan talep/onayı seçilmeli. |
| Zaman dilimi | İşletme konumu ve gösterim yok | DB UTC, işletme IANA timezone, arayüzde yerel zaman. |
| Hesap | E-posta doğrulama, parola sıfırlama, silme yok | Zorunluluk ve mail sağlayıcısı belirlenmeli. |
| Roller | Bir kullanıcı birden çok rol/işletme olabilir mi? | Tek role modelinden ayrı üyelik modeli gerekebilir; cardinality kararı alınmalı. |
| Fiyat | Para birimi, vergi, ödeme yok | Ödeme temel kapsam dışı; para birimi belirlenmeli. |
| Bildirim | Kanal/olay listesi yok | Temel sürüm uygulama içi; e-posta/SMS sağlayıcısı ayrıca kararlaştırılmalı. |
| Yorum | Puan, düzenleme/silme/moderasyon yok | 1–5 ve randevu başına bir yorum önerisi; politika onayı gerekli. |
| Şikâyet | Anonimlik, SLA, ek dosya yok | Girişli ve metin-only başlangıç önerisi; durumlar tanımlanmalı. |
| Audit/privacy | Saklama süresi ve PII kapsamı yok | Hassas alanları loglamama; erişim/retention hukuki ve ürün onayı bekler. |
| Performans | Yük, SLA, erişilebilirlik hedefi yok | Ölçülebilir hedefleri altyapı/ürün sahibi belirlemeli. |
| İşletme yayınlama | Admin onayı gerekiyor mu? | Taslak/yayınlandı yaşam döngüsü kararı alınmalı. |
| AI | Kullanıcı, veri, saklama ve risk sınırı yok | Admin salt okunur prototip; PII ve karar otomasyonu hariç, onay gerekli. |
| Dağıtım | Ortam, registry, secrets, izleme yok | İlk aşamada CI build; deploy ortamı sonra tanımlanmalı. |

## İş kuralları ve izlenebilirlik

| ID | Kural | Modül | Test doğrulaması |
|---|---|---|---|
| BR-001 | Geçmiş başlangıç zamanına randevu alınamaz. | Appointment | Unit (Clock), integration, E2E |
| BR-002 | İşletme kapalı saatinde randevu açılamaz. | Working Hours/Appointment | Unit, integration, E2E |
| BR-003 | Çalışanın izinli aralığında randevu açılamaz. | Employee Leaves/Appointment | Unit, integration |
| BR-004 | Aynı çalışanın çakışan aktif randevusu olamaz. | Appointment | Unit, PostgreSQL eşzamanlı integration |
| BR-005 | Müşteri yalnız kendi randevusunu yönetir. | Authorization/Appointment | Unit, security integration, Selenium |
| BR-006 | İşletme sahibi yalnız kendi işletmesini yönetir. | Authorization/Business | Unit, security integration, Selenium |
| BR-007 | Çalışan yalnız atanmış randevuyu yönetir. | Authorization/Appointment | Unit, security integration, Selenium |
| BR-008 | Tamamlanmamış randevu değerlendirilemez. | Reviews | Unit, integration, Selenium |
| BR-009 | İptal slotu yeniden müsait olur. | Appointment/Availability | Unit, integration, E2E |
| BR-010 | Eşzamanlı istek çift rezervasyon oluşturmaz. | Appointment/DB | PostgreSQL concurrency integration |

## Teknik gereksinimler ve doğrulama

| ID | Teknik gereksinim | Modül | Doğrulama |
|---|---|---|---|
| NFR-001 | Java 17 ve belirtilen Spring/Maven ekosistemiyle kurulmalıdır. | Build/Config | CI compile |
| NFR-002 | PostgreSQL ilişkisel bütünlüğü constraint'lerle korunmalıdır. | Repository/DB | Integration |
| NFR-003 | Parola düz metin saklanmamalı, Spring Security encoder kullanılmalıdır. | Security | Unit + integration |
| NFR-004 | Her istek rol ve kaynak sahipliği bakımından denetlenmelidir. | Security | Security integration |
| NFR-005 | Domain hataları hassas veri sızdırmayan kararlı yanıtla gösterilmelidir. | Exception/Controller | Unit + integration |
| NFR-006 | Zaman DB'de UTC, işletme timezone'u ile yorumlanmalıdır. | Config/Appointment | Unit + integration |
| NFR-007 | Hassas yönetim ve randevu durum değişiklikleri audit edilebilmelidir. | Audit | Integration |
| NFR-008 | Thymeleaf/Bootstrap rol bazlı ekran sunmalıdır. | MVC/UI | Selenium |
| NFR-009 | Kritik akışlar unit, integration ve E2E otomasyonundan geçmelidir. | Test | GitHub Actions |
| NFR-010 | Build/test GitHub Actions'ta tekrarlanabilir olmalıdır. | CI/CD | Workflow run |
| NFR-011 | Uygulama Docker image olarak paketlenebilmelidir. | Delivery | Docker build |
| NFR-012 | Ollama adaptörü başarısız olduğunda ana akışı bozmamalıdır. | AI/Config | Adapter unit + mocked integration |
| NFR-013 | Hatalar request ID ile ilişkilendirilip izlenebilir olmalıdır. | Exception/Audit | Integration/log assertion |

NFR-001/011 teknoloji hedefidir. Latency, availability ve güvenlik standardı verilmemiştir; ölçülebilir NFR hedefleri karar sahibinden gelmelidir.

## 10 günlük temel teslim planı

- Gün 1: gereksinim ve tasarım (bu doküman seti).
- Gün 2: iskelet, PostgreSQL, güvenlik, temel şema.
- Gün 3: kullanıcı/rol, işletme/kategori CRUD.
- Gün 4: çalışan, hizmet, çalışma saati/izin.
- Gün 5: uygunluk ve atomik rezervasyon.
- Gün 6: durum geçişleri, geçmiş, iptal.
- Gün 7: ana müşteri ve işletme Thymeleaf akışları.
- Gün 8: bildirim kaydı, yorum, şikâyet, audit, temel admin görünümü.
- Gün 9: unit/integration ve kritik Selenium akışları, CI.
- Gün 10: hata düzeltme, Docker build, dokümantasyon ve demo.

### 10 günde temel kapsam dışı öneriler

Ödeme, SMS/e-posta sağlayıcı entegrasyonu, otomatik çalışan ataması, karmaşık vardiya/istisna takvimi, izin onay iş akışı (ürün seçmezse), çoklu rol/işletme üyeliği, gerçek zamanlı güncelleme, gelişmiş raporlama, AI otomatik işlemleri/serbest sorgu, production deployment/ölçekleme ve hukuki retention politikaları ayrı faza alınmalıdır.

## Kodlamaya başlama karar kapıları

Randevu durum/iptal akışı, çalışan seçimi, işletme istisna saatleri, rol üyeliği cardinality, işletme yayınlama, para birimi ve harici bildirim gereksinimi en azından temel seviyede karara bağlanmalıdır. Kararı olmayan madde öneri olarak kalır; onaylanmış gereksinim sayılmaz.
