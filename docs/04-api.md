# 4. API Endpoint Taslağı

REST taslağı, Thymeleaf ekranlarının kullandığı aynı uygulama servislerini dışarı açmak için tasarlanmıştır. `/api/v1` öneki öneridir. Kimlik doğrulama oturum tabanlı Spring Security ile; CSRF koruması tarayıcı formlarında etkin tutulur. JSON API için CSRF politikası ve gerekirse token stratejisi kararlaştırılmalıdır.

| Metot | Endpoint | Yetki / amaç |
|---|---|---|
| POST | `/api/v1/auth/register` | Anonim; müşteri kaydı |
| POST | `/api/v1/auth/login` | Anonim; giriş |
| POST | `/api/v1/auth/logout` | Girişli; çıkış |
| GET | `/api/v1/users/me` | Tüm roller; kendi profilini oku |
| PATCH | `/api/v1/users/me` | Tüm roller; kendi profilini güncelle |
| GET | `/api/v1/admin/users` | SYSTEM_ADMIN; kullanıcı arama |
| PATCH | `/api/v1/admin/users/{id}/status` | SYSTEM_ADMIN; kullanıcı etkinliği |
| GET | `/api/v1/categories` | Anonim; kategorileri listele |
| POST | `/api/v1/admin/categories` | SYSTEM_ADMIN; kategori oluştur |
| PUT | `/api/v1/admin/categories/{id}` | SYSTEM_ADMIN; güncelle |
| DELETE | `/api/v1/admin/categories/{id}` | SYSTEM_ADMIN; yalnız kullanılmıyorsa (karar) |
| GET | `/api/v1/businesses` | Anonim; yayınlanan işletmeleri filtrele |
| POST | `/api/v1/businesses` | BUSINESS_OWNER; işletme oluştur |
| GET | `/api/v1/businesses/{id}` | Anonim; yayınlanan işletme ayrıntısı |
| PATCH | `/api/v1/businesses/{id}` | Sahip veya SYSTEM_ADMIN; sahiplik denetimli |
| GET/POST | `/api/v1/businesses/{id}/services` | GET keşif; POST işletme sahibi |
| PUT/DELETE | `/api/v1/businesses/{id}/services/{serviceId}` | İşletme sahibi; güncelle/pasifleştir |
| GET/POST | `/api/v1/businesses/{id}/employees` | GET uygun görünüm; POST işletme sahibi |
| PATCH/DELETE | `/api/v1/businesses/{id}/employees/{employeeId}` | İşletme sahibi; güncelle/pasifleştir |
| GET/PUT | `/api/v1/businesses/{id}/working-hours` | GET keşif; PUT işletme sahibi |
| GET/POST | `/api/v1/employees/{employeeId}/leaves` | Çalışanın kendisi veya işletme sahibi |
| PATCH/DELETE | `/api/v1/leaves/{id}` | İzin değiştir/iptal; akış kararı |
| GET | `/api/v1/availability?serviceId=&date=` | Slot uygunluğu sorgula |
| POST | `/api/v1/appointments` | CUSTOMER; rezervasyon dene |
| GET | `/api/v1/appointments` | Role göre kendi/işletme/atanmış liste |
| GET | `/api/v1/appointments/{id}` | İlgili müşteri, işletme sahibi veya atanmış çalışan |
| POST | `/api/v1/appointments/{id}/accept` | İşletme sahibi/atanmış çalışan |
| POST | `/api/v1/appointments/{id}/reject` | İşletme sahibi/atanmış çalışan |
| POST | `/api/v1/appointments/{id}/cancel` | Müşteri sahibi veya yetkili; politikaya bağlı |
| POST | `/api/v1/appointments/{id}/complete` | İşletme sahibi/atanmış çalışan |
| GET | `/api/v1/appointments/{id}/history` | İlgili taraflar; geçmiş salt okunur |
| GET | `/api/v1/notifications` | Girişli; kendi bildirimleri |
| PATCH | `/api/v1/notifications/{id}/read` | Bildirim sahibi |
| POST | `/api/v1/appointments/{id}/review` | CUSTOMER; tamamlanmış randevu sahibi |
| GET | `/api/v1/businesses/{id}/reviews` | Anonim; görünür yorumlar |
| POST | `/api/v1/complaints` | Girişli kullanıcı; şikâyet aç |
| GET | `/api/v1/complaints` | Kullanıcı kendininkini; admin tümünü |
| PATCH | `/api/v1/admin/complaints/{id}` | SYSTEM_ADMIN; durum/çözüm güncelle |
| GET | `/api/v1/admin/dashboard` | SYSTEM_ADMIN; temel metrikler |
| GET | `/api/v1/admin/audit-logs` | SYSTEM_ADMIN; filtreli audit listele |

DELETE, referanslı hizmet/çalışan gibi kayıtlarda fiziksel silme yerine pasifleştirme olabilir; sözleşme karara bağlanmalıdır. Hata gövdesi `{code, message, fieldErrors, requestId}` biçiminde önerilir. 403 yetkisiz, 404 bulunamayan, 400/422 doğrulama ve 409 rezervasyon çakışması için kullanılır.
