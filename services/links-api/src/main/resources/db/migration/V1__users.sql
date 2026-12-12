-- Users own links. R1 has a single seeded default user (V4); R2 adds identity columns.
CREATE TABLE users (
    id         uuid        PRIMARY KEY,
    created_at timestamptz NOT NULL DEFAULT date_trunc('milliseconds', now())
);
