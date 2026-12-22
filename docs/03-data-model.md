# 3. İlişkisel Veri Modeli

PostgreSQL; UUID primary key önerisi. Zaman damgaları `timestamptz` UTC saklanır; işletmenin IANA timezone alanı yerel takvim yorumlaması içindir. Para için `numeric(12,2)` önerilir. ENUM yerine ilk teslimde doğrulamalı `varchar` kullanımı geçişleri esnek kılar. Alan zorunluluğu ayrıca belirtilmedikçe `NOT NULL` temel alanlarda, opsiyonel açıklama/metadata alanlarında NULL'dır.

## Tablolar

| Tablo (PK) | Alanlar | FK / kısıt |
|---|---|---|
| `users (id uuid)` | email varchar(320), password_hash varchar(255), first_name varchar(100), last_name varchar(100), phone varchar(40) NULL, role varchar(30), enabled boolean, created_at timestamptz, updated_at timestamptz | email unique; role CUSTOMER/BUSINESS_OWNER/EMPLOYEE/SYSTEM_ADMIN |
| `business_categories (id uuid)` | name varchar(120), slug varchar(140), description text NULL, active boolean | slug unique |
| `businesses (id uuid)` | owner_id uuid, category_id uuid, name varchar(180), description text NULL, address text, timezone varchar(80), phone varchar(40) NULL, status varchar(30), created_at timestamptz | owner→users, category→business_categories |
| `business_employees (id uuid)` | business_id uuid, user_id uuid, title varchar(120) NULL, active boolean, joined_at timestamptz | business→businesses, user→users; (business_id,user_id) unique |
| `services (id uuid)` | business_id uuid, name varchar(160), description text NULL, duration_minutes int, price numeric(12,2), currency char(3), active boolean | business→businesses; duration > 0; price >= 0 |
| `business_working_hours (id uuid)` | business_id uuid, day_of_week smallint, opens_at time, closes_at time, active boolean | business→businesses; day 1..7; opens < closes |
| `employee_leaves (id uuid)` | business_employee_id uuid, starts_at timestamptz, ends_at timestamptz, status varchar(30), reason text NULL, created_at timestamptz | business_employee→business_employees; starts < ends |
| `appointments (id uuid)` | customer_id uuid, business_id uuid, employee_id uuid, service_id uuid, starts_at timestamptz, ends_at timestamptz, status varchar(30), customer_note text NULL, cancellation_reason text NULL, created_at timestamptz, updated_at timestamptz | customer→users, business→businesses, employee→business_employees, service→services; starts < ends |
| `appointment_status_history (id uuid)` | appointment_id uuid, from_status varchar(30) NULL, to_status varchar(30), actor_user_id uuid NULL, note text NULL, changed_at timestamptz | appointment→appointments, actor→users |
| `notifications (id uuid)` | user_id uuid, appointment_id uuid NULL, type varchar(60), title varchar(180), body text, read_at timestamptz NULL, created_at timestamptz | user→users, appointment→appointments |
| `reviews (id uuid)` | appointment_id uuid, customer_id uuid, business_id uuid, rating smallint, comment text NULL, moderation_status varchar(30), created_at timestamptz | appointment→appointments, customer→users, business→businesses; rating 1..5; appointment unique (öneri: bir yorum/rezervasyon) |
| `complaints (id uuid)` | reporter_user_id uuid, business_id uuid NULL, appointment_id uuid NULL, subject varchar(180), description text, status varchar(30), resolution_note text NULL, created_at timestamptz, updated_at timestamptz | reporter→users, business→businesses, appointment→appointments |
| `audit_logs (id uuid)` | actor_user_id uuid NULL, action varchar(100), entity_type varchar(100), entity_id uuid NULL, occurred_at timestamptz, details jsonb NULL, request_id varchar(100) NULL | actor→users; append-only uygulama politikası |
| `business_holidays (id uuid)` | business_id uuid, starts_at timestamptz, ends_at timestamptz, label varchar(160) NULL | business→businesses; starts < ends; öneri tablo, kapalı gün/saat desteği |
| `password_reset_tokens (id uuid)` | user_id uuid, token_hash varchar(255), expires_at timestamptz, used_at timestamptz NULL | user→users; ham token saklanmaz; kapsam/onay kararı bekler |

İlk 14 tablo zorunlu modülleri, ilave 2 tablo önerilen ihtiyaçları karşılar. Durum sözlüğü ve `business_working_hours` gün numaralandırması API sözleşmesinde sabitlenmelidir. Tarih aralıklarının sınır semantiği [açık kararlar](07-decisions-and-scope.md)'dadır.

## ER diyagramı

```mermaid
erDiagram
  USERS ||--o{ BUSINESSES : owns
  BUSINESS_CATEGORIES ||--o{ BUSINESSES : classifies
  BUSINESSES ||--o{ BUSINESS_EMPLOYEES : has
  USERS ||--o{ BUSINESS_EMPLOYEES : member
  BUSINESSES ||--o{ SERVICES : offers
  BUSINESSES ||--o{ BUSINESS_WORKING_HOURS : opens
  BUSINESS_EMPLOYEES ||--o{ EMPLOYEE_LEAVES : takes
  USERS ||--o{ APPOINTMENTS : books
  BUSINESSES ||--o{ APPOINTMENTS : receives
  BUSINESS_EMPLOYEES ||--o{ APPOINTMENTS : assigned
  SERVICES ||--o{ APPOINTMENTS : requested
  APPOINTMENTS ||--o{ APPOINTMENT_STATUS_HISTORY : changes
  USERS ||--o{ APPOINTMENT_STATUS_HISTORY : acts
  USERS ||--o{ NOTIFICATIONS : receives
  APPOINTMENTS o|--o{ NOTIFICATIONS : triggers
  APPOINTMENTS ||--o| REVIEWS : reviewed
  USERS ||--o{ REVIEWS : writes
  BUSINESSES ||--o{ REVIEWS : receives
  USERS ||--o{ COMPLAINTS : reports
  BUSINESSES o|--o{ COMPLAINTS : concerns
  APPOINTMENTS o|--o{ COMPLAINTS : concerns
  USERS o|--o{ AUDIT_LOGS : performs
  BUSINESSES ||--o{ BUSINESS_HOLIDAYS : closes
  USERS ||--o{ PASSWORD_RESET_TOKENS : resets
```

ER ilişki notasyonu yüksek seviyededir; FK nullable olup olmaması tablo alanlarında tanımlanmıştır.

## Rezervasyon çakışma dayanıklılığı

Öneri: `appointments` için aktif durumlar üzerinde çalışan+zaman aralığı exclusion constraint (PostgreSQL `tstzrange`, GiST ve btree_gist) ile yarış durumunda veritabanı son savunma hattı olur. Uygulama servisi aynı transaction'da süreyi doğrular, uygunluk kontrolü yapar ve çakışma kısıtı hatasını kullanıcıya 409'a dönüştürür. Ürün kararı alınana kadar aktif durum kümesi ve aralık sınırları tanımlanmış değildir.
