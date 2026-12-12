-- Tags attached to a link; removed together with the link.
CREATE TABLE link_tags (
    link_id uuid NOT NULL REFERENCES links (id) ON DELETE CASCADE,
    tag     text NOT NULL,
    PRIMARY KEY (link_id, tag)
);

-- Tag filter (LS-009).
CREATE INDEX link_tags_tag_idx ON link_tags (tag);
