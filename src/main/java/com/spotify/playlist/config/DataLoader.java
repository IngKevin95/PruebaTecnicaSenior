package com.spotify.playlist.config;

import com.spotify.playlist.entity.Playlist;
import com.spotify.playlist.entity.Song;
import com.spotify.playlist.repository.PlaylistRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Populates database with sample data on application startup.
 * H2 in-memory database is recreated each startup (ddl-auto: create-drop).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final PlaylistRepository playlistRepository;

    @Override
    public void run(String... args) throws Exception {
        log.info("Loading sample data into H2 database...");

        if (!playlistRepository.existsByName("My Favorite Songs")) {
            // Create sample playlist
            Playlist playlist = Playlist.builder()
                .name("My Favorite Songs")
                .description("Collection of my favorite tracks")
                .owner("testuser")
                .build();

            // Add songs
            Song song1 = Song.builder()
                .title("Blinding Lights")
                .artist("The Weeknd")
                .genre("Synthwave")
                .playlist(playlist)
                .build();

            Song song2 = Song.builder()
                .title("Levitating")
                .artist("Dua Lipa")
                .genre("Pop")
                .playlist(playlist)
                .build();

            Song song3 = Song.builder()
                .title("Do I Wanna Know?")
                .artist("Arctic Monkeys")
                .genre("Indie Rock")
                .playlist(playlist)
                .build();

            playlist.getSongs().add(song1);
            playlist.getSongs().add(song2);
            playlist.getSongs().add(song3);

            // Save to database
            playlistRepository.save(playlist);

            log.info("Sample data loaded successfully. Playlist ID: {}", playlist.getId());
        } else {
            log.info("Sample data already exists. Skipping load.");
        }
    }
}
