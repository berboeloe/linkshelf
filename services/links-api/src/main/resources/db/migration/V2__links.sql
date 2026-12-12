-- Saved links. Timestamps are written by the application with millisecond precision.
-- uuidv7() is built into Postgres 18; v7 ids start with a timestamp, so they sort by creation time.
CREATE TABLE links (
    id         uuid        PRIMARY KEY DEFAULT uuidv7(),
    owner_id   uuid        NOT NULL REFERENCES users (id),
    url        text        NOT NULL,
    title      text,
    note       text,
    created_at timestamptz NOT NULL,
    updated_at timestamptz NOT NULL,
    CONSTRAINT links_owner_url_unique UNIQUE (owner_id, url)
);

-- Listing (LS-008): newest first per owner, id as tie-breaker.
CREATE INDEX links_owner_created_idx ON links (owner_id, created_at DESC, id DESC);
