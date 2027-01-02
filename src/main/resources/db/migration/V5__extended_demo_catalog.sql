-- Additional fictional businesses for the local catalog and workspace.
INSERT INTO business_categories(id,name,slug,description) VALUES
('00000000-0000-0000-0000-000000000004','Optik','optik','Optik mağazaları'),
('00000000-0000-0000-0000-000000000005','Eğitim','egitim','Bireysel ders ve eğitim'),
('00000000-0000-0000-0000-000000000006','Evcil Hayvan Bakımı','hayvan-bakimi','Evcil hayvan bakım hizmetleri'),
('00000000-0000-0000-0000-000000000007','Bisiklet','bisiklet','Bisiklet bakım hizmetleri'),
('00000000-0000-0000-0000-000000000008','Atölye ve Sanat','atolye-sanat','Sanat ve el işi atölyeleri');

WITH catalog(n,name,category,address) AS (VALUES
 (3,'Lale Pilates',2,'Kadıköy, İstanbul'),
 (4,'Mercek Optik',4,'Beşiktaş, İstanbul'),
 (5,'Nefes Akademi',5,'Üsküdar, İstanbul'),
 (6,'Pati Bakım Evi',6,'Ataşehir, İstanbul'),
 (7,'Rota Bisiklet',7,'Şişli, İstanbul'),
 (8,'Vera Seramik',8,'Beyoğlu, İstanbul')
)
INSERT INTO businesses(id,owner_id,category_id,name,address,timezone,status,description)
SELECT ('20000000-0000-0000-0000-'||lpad(n::text,12,'0'))::uuid,
 '10000000-0000-0000-0000-000000000002',
 ('00000000-0000-0000-0000-'||lpad(category::text,12,'0'))::uuid,
 name,address,'Europe/Istanbul','ACTIVE',name||' yerel örnek işletme kaydı.'
FROM catalog;

WITH staff(n,business,first_name,last_name,title) AS (VALUES
 (6,3,'Selin','Akın','Pilates eğitmeni'),(7,3,'Bora','Yalçın','Pilates eğitmeni'),
 (8,4,'Derya','Şen','Optisyen'),(9,4,'Ozan','Polat','Optisyen'),
 (10,5,'İpek','Güneş','Eğitmen'),(11,5,'Mert','Ergin','Eğitmen'),
 (12,6,'Lina','Demir','Bakım uzmanı'),(13,6,'Arda','Öz','Bakım uzmanı'),
 (14,7,'Deniz','Koç','Bisiklet teknisyeni'),(15,7,'Seda','Kurt','Bisiklet teknisyeni'),
 (16,8,'Aslı','Eren','Seramik eğitmeni'),(17,8,'Kerem','Acar','Seramik eğitmeni')
)
INSERT INTO users(id,email,password_hash,first_name,last_name,role)
SELECT ('10000000-0000-0000-0000-'||lpad(n::text,12,'0'))::uuid,
 'catalog-employee-'||n||'@example.invalid','demo-only',first_name,last_name,'EMPLOYEE' FROM staff;

WITH staff(n,business,title) AS (VALUES
 (6,3,'Pilates eğitmeni'),(7,3,'Pilates eğitmeni'),
 (8,4,'Optisyen'),(9,4,'Optisyen'),(10,5,'Eğitmen'),(11,5,'Eğitmen'),
 (12,6,'Bakım uzmanı'),(13,6,'Bakım uzmanı'),
 (14,7,'Bisiklet teknisyeni'),(15,7,'Bisiklet teknisyeni'),
 (16,8,'Seramik eğitmeni'),(17,8,'Seramik eğitmeni')
)
INSERT INTO business_employees(id,business_id,user_id,title)
SELECT ('30000000-0000-0000-0000-'||lpad((n-2)::text,12,'0'))::uuid,
 ('20000000-0000-0000-0000-'||lpad(business::text,12,'0'))::uuid,
 ('10000000-0000-0000-0000-'||lpad(n::text,12,'0'))::uuid,title FROM staff;

WITH offerings(n,business,name,minutes,price) AS (VALUES
 (4,3,'Bireysel pilates',60,1100),(5,3,'Reformer başlangıç',45,850),
 (6,4,'Gözlük uyum kontrolü',30,350),(7,4,'Çerçeve ayarı',30,250),
 (8,5,'İngilizce özel ders',60,900),(9,5,'Matematik özel ders',60,950),
 (10,6,'Tüy bakımı',60,800),(11,6,'Tırnak bakımı',30,400),
 (12,7,'Genel bakım',60,1000),(13,7,'Fren ayarı',30,450),
 (14,8,'Seramik başlangıç',90,1300),(15,8,'Sırlama seansı',60,750)
)
INSERT INTO services(id,business_id,name,duration_minutes,price,currency)
SELECT ('40000000-0000-0000-0000-'||lpad(n::text,12,'0'))::uuid,
 ('20000000-0000-0000-0000-'||lpad(business::text,12,'0'))::uuid,name,minutes,price,'TRY' FROM offerings;

INSERT INTO business_working_hours(id,business_id,day_of_week,opens_at,closes_at)
SELECT gen_random_uuid(),b.id,d,'09:00'::time,'18:00'::time
FROM businesses b CROSS JOIN generate_series(1,6) d
WHERE b.id IN (
 '20000000-0000-0000-0000-000000000003','20000000-0000-0000-0000-000000000004',
 '20000000-0000-0000-0000-000000000005','20000000-0000-0000-0000-000000000006',
 '20000000-0000-0000-0000-000000000007','20000000-0000-0000-0000-000000000008'
);
