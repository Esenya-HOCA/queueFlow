-- Each employee has an independent calendar. Adjacent appointments are allowed.
ALTER TABLE appointments ADD CONSTRAINT appointments_no_overlap
    EXCLUDE USING gist (employee_id WITH =, tstzrange(starts_at, ends_at, '[)') WITH &&)
    WHERE (status IN ('CONFIRMED', 'COMPLETED'));
ALTER TABLE appointments ADD CONSTRAINT appointments_status
    CHECK (status IN ('CONFIRMED', 'CANCELLED', 'COMPLETED'));

-- Local demonstration catalog. These records represent fictional people and businesses.
INSERT INTO users(id,email,password_hash,first_name,last_name,role) VALUES
('10000000-0000-0000-0000-000000000001','customer@example.invalid','demo-only','Deniz','Yılmaz','CUSTOMER'),
('10000000-0000-0000-0000-000000000002','owner@example.invalid','demo-only','Ece','Aydın','BUSINESS_OWNER'),
('10000000-0000-0000-0000-000000000003','employee1@example.invalid','demo-only','Ada','Kaya','EMPLOYEE'),
('10000000-0000-0000-0000-000000000004','employee2@example.invalid','demo-only','Can','Demir','EMPLOYEE'),
('10000000-0000-0000-0000-000000000005','employee3@example.invalid','demo-only','Eren','Arı','EMPLOYEE');
INSERT INTO businesses(id,owner_id,category_id,name,address,timezone,status) VALUES
('20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-000000000001','Mavi Studio','İstanbul','Europe/Istanbul','ACTIVE'),
('20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000002','00000000-0000-0000-0000-000000000003','Kent Oto','İstanbul','Europe/Istanbul','ACTIVE');
INSERT INTO business_employees(id,business_id,user_id,title) VALUES
('30000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000003','Uzman'),
('30000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000001','10000000-0000-0000-0000-000000000004','Uzman'),
('30000000-0000-0000-0000-000000000003','20000000-0000-0000-0000-000000000002','10000000-0000-0000-0000-000000000005','Teknisyen');
INSERT INTO services(id,business_id,name,duration_minutes,price,currency) VALUES
('40000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000001','Saç kesimi',30,450,'TRY'),
('40000000-0000-0000-0000-000000000002','20000000-0000-0000-0000-000000000001','Saç bakımı',60,800,'TRY'),
('40000000-0000-0000-0000-000000000003','20000000-0000-0000-0000-000000000002','Araç kontrolü',45,1200,'TRY');
INSERT INTO business_working_hours(id,business_id,day_of_week,opens_at,closes_at)
SELECT gen_random_uuid(), b.id, d, '09:00'::time, '17:00'::time
FROM businesses b CROSS JOIN generate_series(1,5) d
WHERE b.id IN ('20000000-0000-0000-0000-000000000001','20000000-0000-0000-0000-000000000002');
