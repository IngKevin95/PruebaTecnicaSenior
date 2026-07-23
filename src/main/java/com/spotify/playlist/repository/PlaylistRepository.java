package com.spotify.playlist.repository;

import com.spotify.playlist.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Playlist persistence.
 * Indexed queries for performance: playlist_name, owner_username.
 */
@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    /**
     * Find playlist by name (indexed query).
     * @param name Playlist name
     * @return Optional containing playlist if found
     */
    Optional<Playlist> findByName(String name);

    /**
     * Find all playlists by owner (indexed query).
     * @param owner Owner username
     * @return List of playlists owned by user
     */
    List<Playlist> findByOwner(String owner);

    /**
     * Check if playlist exists by name.
     * @param name Playlist name
     * @return true if exists, false otherwise
     */
    boolean existsByName(String name);

    /**
     * Custom query: find playlists by owner with song count.
     * @param owner Owner username
     * @return List of playlists with metadata
     */
    @Query("SELECT p FROM Playlist p LEFT JOIN FETCH p.songs WHERE p.owner = :owner")
    List<Playlist> findByOwnerWithSongs(@Param("owner") String owner);
}
