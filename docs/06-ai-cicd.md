# 6. AI Agent ve CI/CD

## AI Agent mimarisi (Ollama)

Agent rezervasyon yetkilendirmesi veya iş kararlarının yerine geçmez. 10 günlük temel teslim için sınırlı, salt okunur yönetici yardımcısı prototipi önerilir: doğal dil sorusunu izinli rapor sorgusuna yöneltir veya şikâyet metnini özetler. Ürün/gizlilik onayı olmadan müşteri kişisel verileri Ollama'ya gönderilmez.

### Bileşenler ve veri akışı

1. Yönetici ekranındaki AI yardım formu isteği alır.
2. `AiAssistantController` DTO doğrulaması ve girdi sınırlarını uygular.
3. `AiAssistantService` SYSTEM_ADMIN rolünü ve izinli araç listesini denetler; bağlamı azaltır.
4. Ollama adapter yapılandırılmış yerel endpoint/model'e istek yollar.
5. Model yalnız tanımlı JSON/araç şeması üretebilir; `ReportQueryService` allowlist sorgularını çalıştırır. Serbest metin SQL çalıştırılmaz.
6. Çıktı şema/doğrulama ve sanitize işleminden geçer; yanıt DTO olur. Audit'e içerik yerine işlem türü yazılır.

Akış: soru → rol/doğrulama → veri minimizasyonu → prompt → Ollama → şema doğrulama → izinli rapor → yanıt/audit. Model çıktısı güvenilir kod değildir. Timeout/model yokluğu için fallback gerekir. Prompt injection, PII maskeleme, saklama, telemetri ve model lisansı karara bağlıdır. Serbest SQL/RAG, kullanıcıya dönük otomatik işlem ve dış bulut modeli temel teslim dışıdır.

## GitHub Actions pipeline aşamaları

1. PR ve ana dala push tetikleyicileri.
2. Checkout, JDK 17 kurulumu ve Maven cache.
3. `mvn -B -ntp verify` ile derleme ve yapılandırılmış statik kontroller.
4. JUnit 5/Mockito unit test ve raporların yayımlanması.
5. PostgreSQL hizmeti veya Testcontainers ile integration test.
6. Uygulama+DB ayağa kaldırılarak Selenium headless E2E; rapor/ekran görüntüsü artefact'i.
7. Başarılı build'de jar ve Docker image, commit SHA etiketi.
8. Bağımlılık/container güvenlik taraması (araç/politika kararı bekler).
9. Registry/deploy yalnız ortam ve secrets tanımlanırsa; secrets GitHub secrets'ta tutulur.
10. Deploy sonrası health/smoke kontrolü ve önceki image'e rollback prosedürü.

İlk 10 gün için deploy ortamı, registry ve secret bilgisi verilmemiştir. CI build/test temel hedef, image build öneridir; üretim deploy'u karar bekler. Ollama'yı CI'da indirip çalıştırmak yerine adaptör mock testleri; gerçek model testi isteğe bağlı ayrı job olmalıdır.
