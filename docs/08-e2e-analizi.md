# E2E test analizi

## Senaryo

Selenium Chrome ile takvimi açar, uygun saatte randevu oluşturur, oluşturulan kaydı iptal eder ve iptal durumunu doğrular.

## Son çalıştırma

| Kontrol | Sonuç |
|---|---|
| Maven verify ve JaCoCo | Başarılı |
| JUnit | 4/4 başarılı |
| PostgreSQL entegrasyonu | 2/2 başarılı |
| Selenium E2E | 1 test, 1 hata |

Selenium takvim formunu beklerken zaman aşımına uğradı. `target/e2e-hata.png` ekran görüntüsünde Chrome, `127.0.0.1` için HTTP 403 gösterdi. Randevu oluşturma ve iptal adımlarına ulaşılamadı. 403 yanıtının hangi bileşenden geldiği doğrulanmadı.

## Yapılan düzeltmeler

- Test, oluşturduğu randevuyu başlangıç zamanı ve kayıt kimliğiyle izler.
- İptal sonrasında aynı kaydın `CANCELLED` durumunda olduğunu ve iptal düğmesinin bulunmadığını kontrol eder.
- Sayfadaki toplam randevu sayısına bağımlılık kaldırıldı. Önceden bulunan kayıtlar sonucu etkilemez.
- Oluşturulan kimlik biliniyorsa başarısızlık durumunda açık kalan test randevusu iptal edilir.
- Takvim görünümünün kimlik ve başlangıç zamanını koruması birim testiyle doğrulanır.

## Açık kalan durum

E2E testi henüz başarılı değil. Takvim formunun tarayıcıda açılabildiği bir test ortamında tekrar çalıştırılmalıdır. Test için ayrı PostgreSQL veritabanı kullanılması önerilir. Oluşturma yanıtından sonra kayıt kimliği alınamazsa test kaydı veritabanında kalabilir.

Yerel çalıştırma için PostgreSQL ve Chrome gerekir.

```powershell
mvn -B -ntp "-Dtest=*E2E" test
```