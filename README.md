# QueueFlow

Java 17, Spring Boot ve PostgreSQL ile geliştirilen randevu uygulaması ve CI/CD test otomasyonu örneği.

## Yerel çalışma

Docker ile hazır yerel çalışma alanını açmak için güncel paketi oluşturup dağıtımı başlatın.

~~~powershell
mvn -B -ntp -DskipTests package
docker compose -p queueflow-deploy-test -f compose.ci.yaml up -d --build --wait
~~~

- [İşletmeleri keşfet](http://localhost:8080/business-calendar/explore) üzerinden hizmetleri inceleyip randevu alın.
- [Randevularım](http://localhost:8080/business-calendar) üzerinden kayıtları yönetin.
- [Bildirimler](http://localhost:8080/business-calendar/notifications) üzerinden son işlem bildirimlerini görün.
- [Profilim](http://localhost:8080/business-calendar/profile) ve [Şikâyetlerim](http://localhost:8080/business-calendar/complaints) üzerinden örnek müşteri işlemlerini kullanın.
- [İşletme paneli](http://localhost:8080/business-calendar/workspace) üzerinden günlük ajandayı, hizmet kataloğunu, ekibi, izinleri ve çalışma saatlerini yönetin.
- [Yerel operasyon görünümü](http://localhost:8080/business-calendar/operations) üzerinden özetleri, örnek şikâyet yanıtlarını ve kategorileri yönetin.

Yerel katalogda Mavi Studio, Kent Oto, Lale Pilates, Mercek Optik, Nefes Akademi, Pati Bakım Evi, Rota Bisiklet ve Vera Seramik bulunur. Müşteri ekranı örnek müşteriyi kullanır. Genel kullanıma açılacak bir ürün için gerçek kullanıcı ve işletme süreçleri ayrıca tamamlanmalıdır.

Yerel dağıtımı durdurmak için `docker compose -p queueflow-deploy-test -f compose.ci.yaml stop` komutunu kullanın.

JDK 17, Maven ve Docker gerekir. Docker ile PostgreSQL'i başlatıp uygulamayı çalıştırın.

~~~powershell
docker compose up -d postgres
mvn -B -ntp package
mvn spring-boot:run
~~~

İşletme takvimi http://localhost:8080/business-calendar, örnek takvim http://localhost:8080/calendar adresindedir. Veritabanı bağlantısı `DB_URL`, `DB_USERNAME` ve `DB_PASSWORD` ile değiştirilebilir. Flyway migration'ları başlangıçta uygulanır. Örnek takvim ayrı bir demo tablosu kullanır.

## Test ve yerel CI/CD

Tüm aşamaları çalıştırmak için Docker, JDK 17, Maven ve Chrome gerekir. İlk çalıştırma Docker imajlarını ve Ollama modelini indirebilir.

~~~powershell
powershell -NoProfile -File scripts/ci-local.ps1
~~~

Betik ayrı bir PostgreSQL test ortamı açar, derleme ve birim testlerini, entegrasyon testlerini, Selenium testlerini, Ollama destekli ajanı ve JaCoCo eşiklerini çalıştırır. Ardından Docker test dağıtımını açıp takvim yanıtını doğrular. Betik ortamları durdurmaz. Kontrol sonrasında geçici dağıtımı durdurmak için aşağıdaki komutu kullanabilirsiniz.

~~~powershell
docker compose -p queueflow-deploy-test -f compose.ci.yaml stop
~~~

Aşamaları ayrı çalıştırmak için test veritabanını hazırlayın.

~~~powershell
docker compose -p queueflow-test -f compose.test.yaml up -d --wait
$env:DB_URL = 'jdbc:postgresql://localhost:15432/kuyrukakisi'
mvn -B -ntp clean package
mvn -B -ntp "-Dtest=*IT" test
mvn -B -ntp "-Dtest=*E2E" test
mvn -B -ntp -Pfull-coverage -DskipTests verify
~~~

Test raporları `target/surefire-reports/`, JaCoCo HTML raporu `target/site/jacoco/index.html` altındadır. JaCoCo verisi `target/jacoco.exec` dosyasına eklenir. `clean` önceki raporları siler. Birleşik rapor için testleri aynı derleme dizininde sırayla çalıştırın.

Varsayılan `verify`, rezervasyon kuralları için en az %85 instruction ve %75 branch kapsaması denetler. `full-coverage` profili randevu işlemleri için ayrıca %90 instruction ve %75 branch eşiği uygular. Bunlar sınıf bazlı eşiklerdir.

## Yapay zekâ test ajanı

~~~powershell
java -cp target/classes com.queueflow.agent.TestAjani target/ai-report.md
~~~

Ajan tanımlı iş kuralı senaryolarını çalıştırır. `OLLAMA_URL` verildiğinde model ek sınır durumlarını önceliklendirir. Varsayılan model `qwen2.5:0.5b` olur ve `OLLAMA_MODEL` ile değiştirilebilir. `REQUIRE_LLM=true` model bağlantısı başarısız olduğunda çalışmayı başarısız kılar. Model olmadan yerel katalog çalışır. Yerel CI betiği Ollama'yı başlatır ve model kullanımını zorunlu tutar.

## Jenkins ve GitHub Actions

`Jenkinsfile` derleme, test, JaCoCo, AI ajanı, eşik kontrolü ve Docker test dağıtımı aşamalarını içerir. Jenkins çalıştırıcısının etiketi `queue_flow` olmalıdır. Çalıştırıcıda Java, Maven, Chrome, Docker CLI, curl ve sha256sum gerekir. Docker motoruna erişim ayrıca sağlanmalıdır.

~~~powershell
docker compose -f compose.jenkins.yaml up -d
docker compose -f compose.jenkins.yaml ps
~~~

Jenkins arayüzü http://localhost:8081 adresindedir. Port `JENKINS_HTTP_PORT` ile değiştirilebilir. Jenkins üzerinde Pipeline işi oluşturup SCM deposunu, dalı ve `Jenkinsfile` yolunu seçin. Jenkins verileri `jenkins-home` volume içinde kalır.

GitHub Actions, main dalına push, pull request ve elle başlatma ile çalışır. Main dalına push sonrasında başarılı aşamaların ardından geçici Docker dağıtımı doğrulanır. GitHub ve Jenkins üzerindeki canlı çalıştırma sonuçları ilgili sistemlerden kontrol edilmelidir.

## Kapsam

Randevu oluşturma, iptal, saat değiştirme ve işletme takvimi akışları otomasyonla doğrulanır. Belgelerdeki tüm kullanıcı ve işletme yönetimi iş akışları henüz uygulanmamıştır. Tasarım taslakları [docs/](docs/README.md) klasöründedir. Son E2E doğrulaması [E2E analizi](docs/08-e2e-analizi.md) içinde özetlenir.
