-- Playlist API - PostgreSQL Initialization Script
-- Runs automatically when PostgreSQL container starts

-- Create PLAYLISTS table
CREATE TABLE IF NOT EXISTS playlists (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    owner_username VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes on frequently queried columns
CREATE INDEX idx_playlists_name ON playlists(name);
CREATE INDEX idx_playlists_owner ON playlists(owner_username);

-- Create SONGS table
CREATE TABLE IF NOT EXISTS songs (
    id SERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    artist VARCHAR(255) NOT NULL,
    genre VARCHAR(100) NOT NULL,
    playlist_id INTEGER NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
    added_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for song lookups
CREATE INDEX idx_songs_playlist ON songs(playlist_id);
CREATE INDEX idx_songs_genre ON songs(genre);

-- Insert sample data
INSERT INTO playlists (name, description, owner_username, created_at, updated_at)
VALUES (
    'My Favorite Songs',
    'Collection of my favorite tracks',
    'testuser',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

INSERT INTO songs (title, artist, genre, playlist_id, added_at)
VALUES 
    ('Blinding Lights', 'The Weeknd', 'Synthwave', 1, CURRENT_TIMESTAMP),
    ('Levitating', 'Dua Lipa', 'Pop', 1, CURRENT_TIMESTAMP),
    ('Do I Wanna Know?', 'Arctic Monkeys', 'Indie Rock', 1, CURRENT_TIMESTAMP),
    ('Elephant', 'Tame Impala', 'Psychedelic Rock', 1, CURRENT_TIMESTAMP),
    ('Good Days', 'SZA', 'R&B', 1, CURRENT_TIMESTAMP);

-- Verify data
SELECT 'Playlists created:' as info;
SELECT COUNT(*) as playlist_count FROM playlists;

SELECT 'Songs created:' as info;
SELECT COUNT(*) as song_count FROM songs;
