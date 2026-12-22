# 1. Kapsam ve Gereksinimler

## Amaç ve kapsam

QueueFlow; müşterinin işletme/hizmet/çalışan seçip randevu talep etmesini ve izlemesini, işletmenin hizmet/çalışan/çalışma takvimi ve randevularını yönetmesini, yöneticilerin sistemi denetlemesini sağlayan web uygulamasıdır. Kimlik doğrulama, rol ve sahiplik bazlı yetkilendirme, randevu yaşam döngüsü, durum geçmişi, bildirim kaydı, yorum/şikâyet ve denetim izi kapsam modülleridir.

Temel teslim, tek uygulama olarak katmanlı Spring Boot, PostgreSQL ve Thymeleaf tabanlıdır. Ödeme, çoklu dil, gerçek zamanlı sohbet ve üretim seviyesinde dağıtık mimari temel kapsam dışı önerilmiştir; [kararlar](07-decisions-and-scope.md).

## Kullanıcı senaryoları

1. **Müşteri kayıt/giriş:** kayıt olur veya giriş yapar; sistem rolünü ve erişimini doğrular.
2. **Hizmet keşfi:** kategorilere ve işletmelere bakar, işletme hizmetlerini ve uygun çalışan/zaman seçeneklerini görür.
3. **Randevu talebi:** hizmet, çalışan, başlangıç zamanı seçer; sistem takvim/izin/çakışma kontrollerini atomik uygular ve talep oluşturur.
4. **Randevu takibi:** müşteri kendi randevularını listeler, izin verilen durumlarda iptal talep eder ve geçmişi görür.
5. **İşletme yönetimi:** sahibi kendi işletme profilini, hizmetlerini, çalışanlarını ve çalışma saatlerini düzenler.
6. **Randevu işleme:** işletme yetkilisi veya atanmış çalışan kendisine yetkili randevuyu kabul/ret/tamamlandı/iptal durumuna geçirir; gerekçe ve geçmiş kaydedilir.
7. **Çalışan izinleri:** çalışan izin kaydı talep eder veya işletme yöneticisi izin takvimini yönetir (onay akışı karara bağlı).
8. **Geri bildirim:** müşteri tamamlanan randevuyla ilişkili yorum bırakır; şikâyeti gönderir ve durumunu izler.
9. **Yönetim:** sistem yöneticisi kullanıcıları, kategorileri ve şikâyetleri inceler; özet dashboard metriklerini görür.
10. **Bildirim:** olaydan sonra uygulama içi bildirim kaydı üretilir; e-posta/kanal seçimi karara bağlıdır.

## Fonksiyonel gereksinimler

| ID | Gereksinim | Modül | Doğrulama |
|---|---|---|---|
| FR-001 | Kullanıcı kayıt, giriş ve çıkış yapabilmelidir. | Authentication | U, I, E |
| FR-002 | Sistem rol ve kaynak sahipliğine göre erişimi reddetmelidir. | Authorization | U, I, E |
| FR-003 | Kullanıcı kendi profilini görüntüleyip güncelleyebilmelidir. | User Management | U, I, E |
| FR-004 | Yetkili yönetici kullanıcıları arayıp etkin/pasif yapabilmelidir. | User Management | U, I, E |
| FR-005 | İşletme sahibi kendi işletme profilini oluşturup yönetebilmelidir. | Business Management | U, I, E |
| FR-006 | Sistem yöneticisi işletme kategorilerini yönetebilmelidir. | Business Categories | U, I, E |
| FR-007 | İşletme sahibi kendi çalışanlarını ekleyip/düzenleyip pasifleştirebilmelidir. | Employee Management | U, I, E |
| FR-008 | İşletme sahibi hizmet tanımı, süre ve fiyatını yönetebilmelidir. | Service Management | U, I, E |
| FR-009 | Yetkili kullanıcı işletme haftalık çalışma saatlerini yönetebilmelidir. | Working Hours | U, I, E |
| FR-010 | Çalışan/işletme yetkilisi izin zaman aralıklarını kaydedebilmelidir. | Employee Leaves | U, I, E |
| FR-011 | Müşteri işletme/hizmet/çalışan ve müsait zamanları keşfedebilmelidir. | Business/Service/Appointment | U, I, E |
| FR-012 | Müşteri uygun zaman için randevu oluşturabilmelidir. | Appointment Management | U, I, E |
| FR-013 | Yetkili taraf randevuyu geçerli durum geçişiyle işleyebilmelidir. | Appointment Management | U, I, E |
| FR-014 | Müşteri kendi randevularını görüntüleyip uygun olanı iptal edebilmelidir. | Appointment Management | U, I, E |
| FR-015 | Her durum değişikliği aktör, zaman ve durumla geçmişte saklanmalıdır. | Status History | U, I |
| FR-016 | Sistem randevu olaylarına bağlı uygulama içi bildirim kaydı oluşturmalıdır. | Notifications | U, I |
| FR-017 | Müşteri tamamlanan randevu için yorum oluşturabilmelidir. | Reviews | U, I, E |
| FR-018 | Kullanıcı şikâyet oluşturup kendi şikâyet durumunu görebilmelidir. | Complaints | U, I, E |
| FR-019 | Yönetici şikâyeti durumlandırıp yanıtlayabilmelidir. | Complaints/Admin | U, I, E |
| FR-020 | Güvenlik açısından önemli yönetim ve durum değişiklikleri audit kaydı üretmelidir. | Audit Logs | U, I |
| FR-021 | Sistem yöneticisi temel kullanıcı/işletme/randevu/şikâyet sayılarını görmelidir. | Admin Dashboard | U, I, E |
| FR-022 | Kullanıcı bildirimlerini listeleyip okundu işaretleyebilmelidir. | Notifications | U, I, E |
| FR-023 | Uygulama form ve işlem hatalarını kullanıcıya tutarlı biçimde göstermelidir. | UI/Exception | U, I, E |

## Teknik olmayan alan politikalarının notu

Randevu iptal penceresi, onay/ret zaman aşımı, para birimi/fiyat vergisi ve izin onay yöntemi verilmemiştir. Bunlar kesin davranış olarak varsayılmamıştır; karar listesi 07 dosyasındadır.
