package com.spotify.playlist.util;

import com.spotify.playlist.entity.Playlist;

import java.util.List;
import java.util.Set;

/**
 * Extrae datos estructurados de playlists.
 * Centraliza la lógica de transformación de entidades a datos de IA.
 */
public class PlaylistDataExtractor {

    private PlaylistDataExtractor() {
        // Utility class
    }

    /**
     * Extrae lista de géneros únicos de una playlist.
     * @param playlist la playlist a procesar
     * @return lista de géneros (nunca null, usa "Unknown" si falta)
     */
    public static List<String> extractGenres(Playlist playlist) {
        if (playlist == null || playlist.getSongs() == null || playlist.getSongs().isEmpty()) {
            return List.of();
        }

        return playlist.getSongs().stream()
                .map(song -> song.getGenre() != null ? song.getGenre() : "Unknown")
                .distinct()
                .toList();
    }

    /**
     * Extrae lista de títulos de canciones de una playlist.
     * @param playlist la playlist a procesar
     * @return lista de títulos (nunca null, usa "Unknown" si falta)
     */
    public static List<String> extractSongTitles(Playlist playlist) {
        if (playlist == null || playlist.getSongs() == null || playlist.getSongs().isEmpty()) {
            return List.of();
        }

        return playlist.getSongs().stream()
                .map(song -> song.getTitle() != null ? song.getTitle() : "Unknown")
                .toList();
    }

    /**
     * Valida si una playlist tiene contenido suficiente para recomendaciones.
     * @param playlist la playlist a validar
     * @return true si tiene al menos 1 canción, false en caso contrario
     */
    public static boolean isPlaylistValid(Playlist playlist) {
        return playlist != null && playlist.getSongs() != null && !playlist.getSongs().isEmpty();
    }

    /**
     * Obtiene cantidad de canciones en la playlist.
     * @param playlist la playlist
     * @return número de canciones (0 si está vacía)
     */
    public static int getSongCount(Playlist playlist) {
        return playlist != null && playlist.getSongs() != null ? playlist.getSongs().size() : 0;
    }
}
