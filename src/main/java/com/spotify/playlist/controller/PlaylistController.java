package com.spotify.playlist.controller;

import com.spotify.playlist.config.RateLimitConfig;
import com.spotify.playlist.entity.Playlist;
import com.spotify.playlist.repository.PlaylistRepository;
import com.spotify.playlist.service.PlaylistRecommendationResponse;
import com.spotify.playlist.service.PlaylistRecommendationService;
import com.spotify.playlist.util.PlaylistDataExtractor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/lists")
@PreAuthorize("isAuthenticated()")
public class PlaylistController {

    private final PlaylistRepository playlistRepository;
    private final PlaylistRecommendationService recommendationService;
    private final RateLimitConfig.RateLimitService rateLimitService;

    /**
     * Constructor con inyección de dependencias.
     */
    public PlaylistController(PlaylistRepository playlistRepository,
                             PlaylistRecommendationService recommendationService,
                             RateLimitConfig.RateLimitService rateLimitService) {
        this.playlistRepository = playlistRepository;
        this.recommendationService = recommendationService;
        this.rateLimitService = rateLimitService;
    }

    /**
     * GET /api/lists/{listName}
     *
     * Obtiene una playlist por nombre.
     *
     * @param listName nombre único de la playlist
     * @return playlist si existe, 404 si no
     */
    @GetMapping("/{listName}")
    public ResponseEntity<?> getPlaylist(@PathVariable String listName) {
        var playlist = playlistRepository.findByName(listName);
        if (playlist.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "Playlist not found"));
        }
        return ResponseEntity.ok(playlist.get());
    }

    /**
     * POST /api/lists
     *
     * Crea una nueva playlist con nombre y descripción opcional.
     *
     * Body esperado:
     * {
     *   "name": "Mi Playlist",
     *   "description": "Descripción opcional"
     * }
     *
     * @param body mapa con "name" (requerido) y "description" (opcional)
     * @return playlist creada (201) o error (400/409)
     */
    @PostMapping
    public ResponseEntity<?> createPlaylist(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String description = body.get("description");

        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Playlist name is required"));
        }

        if (playlistRepository.findByName(name).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("error", "Playlist with this name already exists"));
        }

        Playlist playlist = Playlist.builder()
                .name(name)
                .description(description)
                .owner(getClientId())
                .build();

        Playlist saved = playlistRepository.save(playlist);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * DELETE /api/lists/{listName}
     *
     * Elimina una playlist por nombre. Acción irreversible.
     *
     * @param listName nombre de la playlist a eliminar
     * @return confirmación de eliminación o 404 si no existe
     */
    @DeleteMapping("/{listName}")
    public ResponseEntity<?> deletePlaylist(@PathVariable String listName) {
        var playlist = playlistRepository.findByName(listName);
        if (playlist.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "Playlist not found"));
        }

        playlistRepository.delete(playlist.get());
        return ResponseEntity.ok(Map.of("message", "Playlist deleted successfully"));
    }

    /**
     * GET /api/lists/{listName}/recommendations
     *
     * Obtiene recomendaciones de canciones basadas en el contenido de la playlist.
     *
     * Comportamiento:
     * - Si la IA responde: devuelve recomendaciones personalizadas (source: "ai")
     * - Si la IA falla: devuelve fallback automático (source: "fallback")
     * - Si la playlist no existe: devuelve 404 Not Found
     * - Si se excede rate limit: devuelve 429 Too Many Requests
     * - Si sin JWT válido: devuelve 403 Forbidden (preautorizado)
     *
     * Resultado cacheado por 1 hora para playlists con mismo contenido.
     *
     * @param listName nombre de la playlist
     * @return respuesta con recomendaciones o error
     */
    @GetMapping("/{listName}/recommendations")
    public ResponseEntity<?> getRecommendations(@PathVariable String listName) {
        String clientId = getClientId();

        // Rate limiting
        if (!rateLimitService.allowRequest(clientId)) {
            log.warn("Rate limit exceeded for client: {}", clientId);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(
                    Map.of("error", "Rate limit exceeded. Max 10 requests per minute."));
        }

        log.info("Fetching recommendations for playlist: {} (client: {})", listName, clientId);

        var playlistOpt = playlistRepository.findByName(listName);
        if (playlistOpt.isEmpty()) {
            log.warn("Playlist not found: {}", listName);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    Map.of("error", "Playlist not found"));
        }

        Playlist playlist = playlistOpt.get();

        // Extrae géneros y títulos usando helper
        List<String> genres = PlaylistDataExtractor.extractGenres(playlist);
        List<String> songTitles = PlaylistDataExtractor.extractSongTitles(playlist);

        // Obtiene recomendaciones (con fallback automático y caché)
        PlaylistRecommendationResponse response = recommendationService.getRecommendations(genres, songTitles);

        return ResponseEntity.ok(response);
    }

    /**
     * Obtiene identificador del cliente (username o IP por defecto).
     * @return identificador único del cliente
     */
    private String getClientId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getName();
        }
        return "anonymous";
    }
}
