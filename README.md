# QueueFlow

Java 17, Spring Boot ve PostgreSQL ile geliştirilen randevu uygulaması ve CI/CD test otomasyonu örneği.

## Yerel çalışma

JDK 17, Maven ve PostgreSQL 17 gerekir. Docker kullanılıyorsa

```powershell
docker compose up -d postgres
mvn -B -ntp package
mvn spring-boot:run
```

Örnek takvim `http://localhost:8080/calendar` adresindedir. Veritabanı bağlantısı `DB_URL`, `DB_USERNAME` ve `DB_PASSWORD` ile değiştirilebilir. Flyway migration'ları başlangıçta uygulanır. Örnek takvim ayrı bir demo tablosu kullanır.

## Testler

| Aşama | Komut | Gereksinim |
|---|---|---|
| Birim | `mvn -B -ntp test` | JDK, Maven |
| Entegrasyon | `mvn -B -ntp "-Dtest=*IT" test` | PostgreSQL |
| E2E | `mvn -B -ntp "-Dtest=*E2E" test` | PostgreSQL, Chrome |
| Test ajanı | `java -cp target/classes com.queueflow.agent.TestAjani target/ai-report.md` | Önce Maven derlemesi |

Entegrasyon testleri kalıcılığı, iptali ve eşzamanlı rezervasyonu doğrular. Selenium örnek takvimde rezervasyon ve iptal akışını çalıştırır. Maven raporları `target/surefire-reports/` altındadır.

## AI test ajanı

Ajan zorunlu iş kuralı senaryolarını çalıştırır. Ollama sağlanırsa ek sınır durumlarını model seçer. Model seçimi tanımlı senaryo kimlikleriyle sınırlıdır. `OLLAMA_URL` ve isteğe bağlı `OLLAMA_MODEL` ortam değişkenlerini ayarlayın. Varsayılan model `qwen2.5:0.5b` olur. `REQUIRE_LLM=true` model bağlantısı başarısız olduğunda aşamayı başarısız kılar. Model olmadan yerel katalog çalışır. Sonuç Markdown olarak yazılır.

## CI/CD ve test dağıtımı

`.github/workflows/ci-cd.yml` push ve pull request olaylarında paketleme ve birim testleri, PostgreSQL entegrasyonu, Selenium ve Ollama ajanı aşamalarını sırayla çalıştırır. Raporlar Actions artefact'larına yüklenir. Başarısız aşama sonraki aşamaları durdurur. `main` dalına push sonrasında Docker Compose ile geçici test ortamı oluşturulur, sayfa yanıtı kontrol edilir ve ortam kapatılır.

Yerel paketlemeden sonra aynı test ortamı

```powershell
docker compose -f compose.ci.yaml up -d --build
docker compose -f compose.ci.yaml down
```

ile çalıştırılabilir. GitHub Actions için uzak üretim ortamı tanımlanmamıştır.

## Mevcut kapsam

Takvim, otomasyonun doğruladığı örnek akıştır. Dokümanlardaki tüm işletme yönetimi, kullanıcı profili, yorum, şikâyet ve bildirim ekranları henüz uygulanmamıştır. Yerel doğrulamada birim ve PostgreSQL entegrasyon testleri geçti. Chrome yerel adrese erişemediği için Selenium doğrulaması tamamlanamadı. Ollama ile gerçek model çalıştırması ve Docker dağıtımı yerelde doğrulanamadı.

Tasarım notları [docs/](docs/README.md) klasöründedir.
