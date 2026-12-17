CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE users (
    id uuid PRIMARY KEY,
    email varchar(320) NOT NULL UNIQUE,
    password_hash varchar(255) NOT NULL,
    first_name varchar(100) NOT NULL,
    last_name varchar(100) NOT NULL,
    phone varchar(40),
    role varchar(30) NOT NULL CHECK (role IN ('CUSTOMER','BUSINESS_OWNER','EMPLOYEE','SYSTEM_ADMIN')),
    enabled boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE business_categories (
    id uuid PRIMARY KEY,
    name varchar(120) NOT NULL,
    slug varchar(140) NOT NULL UNIQUE,
    description text,
    active boolean NOT NULL DEFAULT true
);

CREATE TABLE businesses (
    id uuid PRIMARY KEY,
    owner_id uuid NOT NULL REFERENCES users(id),
    category_id uuid NOT NULL REFERENCES business_categories(id),
    name varchar(180) NOT NULL,
    description text,
    address text NOT NULL,
    timezone varchar(80) NOT NULL,
    phone varchar(40),
    status varchar(30) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE business_employees (
    id uuid PRIMARY KEY,
    business_id uuid NOT NULL REFERENCES businesses(id),
    user_id uuid NOT NULL REFERENCES users(id),
    title varchar(120),
    active boolean NOT NULL DEFAULT true,
    joined_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT uq_business_employee UNIQUE (business_id, user_id)
);

CREATE TABLE services (
    id uuid PRIMARY KEY,
    business_id uuid NOT NULL REFERENCES businesses(id),
    name varchar(160) NOT NULL,
    description text,
    duration_minutes integer NOT NULL CHECK (duration_minutes > 0),
    price numeric(12,2) NOT NULL CHECK (price >= 0),
    currency char(3) NOT NULL,
    active boolean NOT NULL DEFAULT true
);

CREATE TABLE business_working_hours (
    id uuid PRIMARY KEY,
    business_id uuid NOT NULL REFERENCES businesses(id),
    day_of_week smallint NOT NULL CHECK (day_of_week BETWEEN 1 AND 7),
    opens_at time NOT NULL,
    closes_at time NOT NULL,
    active boolean NOT NULL DEFAULT true,
    CONSTRAINT ck_working_hours_order CHECK (opens_at < closes_at)
);

CREATE TABLE employee_leaves (
    id uuid PRIMARY KEY,
    business_employee_id uuid NOT NULL REFERENCES business_employees(id),
    starts_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL,
    status varchar(30) NOT NULL,
    reason text,
    created_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_leave_order CHECK (starts_at < ends_at)
);

CREATE TABLE appointments (
    id uuid PRIMARY KEY,
    customer_id uuid NOT NULL REFERENCES users(id),
    business_id uuid NOT NULL REFERENCES businesses(id),
    employee_id uuid NOT NULL REFERENCES business_employees(id),
    service_id uuid NOT NULL REFERENCES services(id),
    starts_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL,
    status varchar(30) NOT NULL,
    customer_note text,
    cancellation_reason text,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT ck_appointment_order CHECK (starts_at < ends_at)
);

CREATE TABLE appointment_status_history (
    id uuid PRIMARY KEY,
    appointment_id uuid NOT NULL REFERENCES appointments(id),
    from_status varchar(30),
    to_status varchar(30) NOT NULL,
    actor_user_id uuid REFERENCES users(id),
    note text,
    changed_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE notifications (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES users(id),
    appointment_id uuid REFERENCES appointments(id),
    type varchar(60) NOT NULL,
    title varchar(180) NOT NULL,
    body text NOT NULL,
    read_at timestamptz,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE reviews (
    id uuid PRIMARY KEY,
    appointment_id uuid NOT NULL UNIQUE REFERENCES appointments(id),
    customer_id uuid NOT NULL REFERENCES users(id),
    business_id uuid NOT NULL REFERENCES businesses(id),
    rating smallint NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment text,
    moderation_status varchar(30) NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE complaints (
    id uuid PRIMARY KEY,
    reporter_user_id uuid NOT NULL REFERENCES users(id),
    business_id uuid REFERENCES businesses(id),
    appointment_id uuid REFERENCES appointments(id),
    subject varchar(180) NOT NULL,
    description text NOT NULL,
    status varchar(30) NOT NULL,
    resolution_note text,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE audit_logs (
    id uuid PRIMARY KEY,
    actor_user_id uuid REFERENCES users(id),
    action varchar(100) NOT NULL,
    entity_type varchar(100) NOT NULL,
    entity_id uuid,
    occurred_at timestamptz NOT NULL DEFAULT now(),
    details jsonb,
    request_id varchar(100)
);

CREATE TABLE business_holidays (
    id uuid PRIMARY KEY,
    business_id uuid NOT NULL REFERENCES businesses(id),
    starts_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL,
    label varchar(160),
    CONSTRAINT ck_holiday_order CHECK (starts_at < ends_at)
);

CREATE TABLE password_reset_tokens (
    id uuid PRIMARY KEY,
    user_id uuid NOT NULL REFERENCES users(id),
    token_hash varchar(255) NOT NULL,
    expires_at timestamptz NOT NULL,
    used_at timestamptz
);

CREATE INDEX ix_businesses_category_status ON businesses(category_id, status);
CREATE INDEX ix_employees_user_active ON business_employees(user_id, active);
CREATE INDEX ix_services_business_active ON services(business_id, active);
CREATE INDEX ix_leaves_employee_period ON employee_leaves(business_employee_id, starts_at, ends_at);
CREATE INDEX ix_appointments_customer_start ON appointments(customer_id, starts_at);
CREATE INDEX ix_appointments_business_status_start ON appointments(business_id, status, starts_at);
CREATE INDEX ix_appointments_employee_period ON appointments(employee_id, starts_at, ends_at);
CREATE INDEX ix_history_appointment_changed ON appointment_status_history(appointment_id, changed_at);
CREATE INDEX ix_notifications_user_created ON notifications(user_id, created_at DESC);
CREATE INDEX ix_complaints_status_created ON complaints(status, created_at);
CREATE INDEX ix_audit_entity_occurred ON audit_logs(entity_type, entity_id, occurred_at);
CREATE INDEX ix_reset_tokens_user_expiry ON password_reset_tokens(user_id, expires_at);

INSERT INTO business_categories (id, name, slug, description) VALUES
('00000000-0000-0000-0000-000000000001', 'Saç ve Güzellik', 'hair-beauty', 'Saç ve güzellik hizmetleri'),
('00000000-0000-0000-0000-000000000002', 'Sağlık ve Esenlik', 'health-wellness', 'Sağlık ve esenlik hizmetleri'),
('00000000-0000-0000-0000-000000000003', 'Automotive', 'automotive', 'Otomotiv hizmetleri');

