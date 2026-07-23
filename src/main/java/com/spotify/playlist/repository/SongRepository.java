package com.spotify.playlist.repository;

import com.spotify.playlist.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Song persistence.
 * Indexed queries for performance: playlist_id, genre.
 */
@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    /**
     * Find all songs in a playlist (indexed query).
     * @param playlistId Playlist ID
     * @return List of songs in playlist
     */
    List<Song> findByPlaylistId(Long playlistId);

    /**
     * Find all songs by genre (indexed query).
     * @param genre Genre name
     * @return List of songs in genre
     */
    List<Song> findByGenre(String genre);

    /**
     * Delete all songs in a playlist.
     * @param playlistId Playlist ID
     */
    void deleteByPlaylistId(Long playlistId);

    /**
     * Count songs by genre.
     * @param genre Genre name
     * @return Count of songs
     */
    long countByGenre(String genre);

    /**
     * Find unique genres in a playlist.
     * @param playlistId Playlist ID
     * @return List of unique genres
     */
    @Query("SELECT DISTINCT s.genre FROM Song s WHERE s.playlist.id = :playlistId")
    List<String> findGenresByPlaylistId(@Param("playlistId") Long playlistId);
}
