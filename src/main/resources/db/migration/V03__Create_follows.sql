CREATE TABLE feed_follows (
    id UUID PRIMARY KEY,
	created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
	updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    user_id UUID REFERENCES users(id) ON DELETE CASCADE,
    feed_id UUID REFERENCES feeds(id) ON DELETE CASCADE,
    UNIQUE (user_id, feed_id)
);

CREATE TRIGGER feed_follows_set_mtime AFTER UPDATE ON feeds
FOR EACH ROW WHEN NEW.updated_at IS NULL
BEGIN
    UPDATE feed_follows SET updated_at = CURRENT_TIMESTAMP WHERE updated_at IS NULL;
END;

