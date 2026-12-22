-- Isolated demonstration calendar used by the automated test scenarios.
CREATE TABLE demo_bookings (
    id uuid PRIMARY KEY,
    starts_at timestamptz NOT NULL,
    ends_at timestamptz NOT NULL,
    status varchar(20) NOT NULL CHECK (status IN ('CONFIRMED','CANCELLED')),
    CHECK (starts_at < ends_at),
    EXCLUDE USING gist (tstzrange(starts_at, ends_at, '[)') WITH &&)
        WHERE (status = 'CONFIRMED')
);
