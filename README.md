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

## JaCoCo kod kapsama raporu

`mvn -B -ntp verify` birim testlerini çalıştırır ve HTML, XML ve CSV raporlarını `target/site/jacoco/` altında oluşturur. HTML raporu `target/site/jacoco/index.html` dosyasından açılır.

Jenkins, birim, entegrasyon ve E2E testlerinin kapsama verilerini `target/jacoco.exec` dosyasında biriktirir. JaCoCo aşaması birleşik raporu oluşturur ve Jenkins rapor dosyalarını arşivler. Yerelde aynı raporu testlerden sonra `mvn -B -ntp jacoco:report` ile oluşturabilirsiniz.

Şimdilik zorunlu bir kapsama yüzdesi uygulanmıyor.

## AI test ajanı

Ajan zorunlu iş kuralı senaryolarını çalıştırır. Ollama sağlanırsa ek sınır durumlarını model seçer. Model seçimi tanımlı senaryo kimlikleriyle sınırlıdır. `OLLAMA_URL` ve isteğe bağlı `OLLAMA_MODEL` ortam değişkenlerini ayarlayın. Varsayılan model `qwen2.5:0.5b` olur. `REQUIRE_LLM=true` model bağlantısı başarısız olduğunda aşamayı başarısız kılar. Model olmadan yerel katalog çalışır. Sonuç Markdown olarak yazılır.

## Jenkins CI/CD ve test dağıtımı

Ana otomasyon dosyası `Jenkinsfile` olur. GitHub Actions akışı yalnız elle çalıştırılabilir.

Jenkins, kodu alır ve Maven ile paketler. Ardından JUnit, PostgreSQL entegrasyon testleri, Selenium ve Ollama test ajanı çalışır. Bir aşama başarısız olursa sonraki aşamalar çalışmaz. `main` dalında tüm testler geçerse Docker imajı oluşturulur ve geçici test ortamı açılır. Takvim yanıtı kontrol edildikten sonra bu çalıştırmaya ait konteynerler kapatılır. Raporlar Jenkins üzerinde arşivlenir.

### Jenkins kurulumu

1. Jenkins üzerinde Pipeline, Git ve JUnit eklentilerini kullanın.
2. Pipeline şu anda `agent any` kullanır. Çalıştırıcıda Java, Maven, Docker CLI, çalışan Docker motoruna erişim, Chromium, curl ve sha256sum gerekir. Docker portları da çalıştırıcıdan erişilebilir olmalıdır. `Dockerfile.jenkins` Java, Maven, Chromium ve Docker CLI içeren Jenkins imajını oluşturur. Docker motoruna erişim ayrıca sağlanmalıdır.
3. Pipeline işi oluşturun. Pipeline script from SCM seçeneğinde Git deposunu, dalı ve `Jenkinsfile` yolunu belirtin.
4. İlk çalıştırmayı başlatın. Sonraki değişiklikler SCM yoklamasıyla algılanır.

Jenkins için ayrı bir çalışma dizini kullanın. PostgreSQL ve Ollama konteynerleri test sırasında oluşturulur. İlk çalıştırma model ve Docker imajlarını indirebilir. Yerel model için yeterli disk ve bellek gerekir.
### Jenkins'i Docker ile başlatma

```powershell
docker compose -f compose.jenkins.yaml up -d
docker compose -f compose.jenkins.yaml ps
```

Jenkins arayüzü `http://localhost:8081` adresinde açılır. Portu değiştirmek için `JENKINS_HTTP_PORT` ortam değişkenini kullanın. Jenkins verileri `jenkins-home` adlı Docker volume içinde kalır.

```powershell
docker compose -f compose.jenkins.yaml down
```

Jenkins denetleyicisi bu Compose dosyasıyla başlar. Pipeline için yukarıda belirtilen `queueflow` etiketli Linux çalıştırıcısı ayrıca gerekir. Docker hizmeti ve Maven/Chrome araçları bu çalıştırıcıdan kullanılmalıdır.

## Mevcut kapsam

Takvim, otomasyonun doğruladığı örnek akıştır. Dokümanlardaki tüm işletme yönetimi, kullanıcı profili, yorum, şikâyet ve bildirim ekranları henüz uygulanmamıştır. Yerel doğrulamada birim ve PostgreSQL entegrasyon testleri geçti. Chrome yerel adrese erişemediği için Selenium doğrulaması tamamlanamadı. Ollama ile gerçek model çalıştırması ve Docker dağıtımı yerelde doğrulanamadı.

Tasarım notları [docs/](docs/README.md) klasöründedir.
