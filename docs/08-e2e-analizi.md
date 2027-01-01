# E2E test analizi

## Doğrulanan akışlar

Selenium işletme takviminde işletme seçiminin hizmetleri değiştirdiğini, randevu oluşturma ve iptal işlemlerini ve saat değiştirmeyi doğrular. Demo takviminde de tarayıcı üzerinden oluşturma ve iptal akışı çalışır.

## Yerel doğrulama

1 Ocak 2027 tarihinde yerel CI betiği başarıyla tamamlandı. Birim, entegrasyon ve E2E aşamalarının toplamında 68 test geçti. Başarısız, hatalı veya atlanan test yoktu. Dört E2E testi çalıştı.

Birleşik JaCoCo raporunda instruction kapsaması %95,52, satır kapsaması %94,67 ve branch kapsaması %90 olarak ölçüldü. Bu değerler sonraki çalıştırmalarda değişebilir.

Raporlar `target/surefire-reports/` ve `target/site/jacoco/` altında bulunur. AI ajanı sonucu `target/ai-report.md` dosyasındadır.

## Önceki sorunlar

Önceki çalıştırmada HTTP 403 ve tarayıcı zaman aşımı görülmüştü. Son yerel çalıştırmada bu hatalar tekrarlanmadı. Jenkins üzerinde yeni bir çalıştırmanın sonucu ayrıca doğrulanmalıdır.

## Tekrar çalıştırma

~~~powershell
powershell -NoProfile -File scripts/ci-local.ps1
~~~

Yerel çalıştırma için JDK 17, Maven, Docker ve Chrome gerekir.
