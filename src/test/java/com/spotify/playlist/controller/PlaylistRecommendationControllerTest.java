package com.spotify.playlist.controller;

import com.spotify.playlist.entity.Playlist;
import com.spotify.playlist.entity.Song;
import com.spotify.playlist.repository.PlaylistRepository;
import com.spotify.playlist.service.PlaylistRecommendationResponse;
import com.spotify.playlist.service.PlaylistRecommendationService;
import com.spotify.playlist.service.AiRecommendationService;
import com.spotify.playlist.exception.AiServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PlaylistRecommendationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlaylistRepository playlistRepository;

    @MockBean
    private AiRecommendationService aiRecommendationService;

    private Playlist testPlaylist;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Crea una playlist de prueba con canciones
        testPlaylist = Playlist.builder()
                .id(1L)
                .name("Test Playlist")
                .description("A test playlist")
                .owner("testuser")
                .songs(new HashSet<>(Arrays.asList(
                        Song.builder().id(1L).title("Song 1").artist("Artist 1").genre("Rock").build(),
                        Song.builder().id(2L).title("Song 2").artist("Artist 2").genre("Pop").build(),
                        Song.builder().id(3L).title("Song 3").artist("Artist 3").genre("Jazz").build()
                )))
                .build();
    }

    /**
     * TEST 1: Endpoint retorna recomendaciones exitosas de la IA
     * CASO EXITOSO: AI responde con recomendaciones personalizadas
     */
    @Test
    void testRecommendations_AISuccess() throws Exception {
        // Arrange
        List<String> aiRecommendations = Arrays.asList(
                "The Weeknd - Blinding Lights (Synthwave)",
                "Dua Lipa - Levitating (Pop)",
                "Arctic Monkeys - Do I Wanna Know? (Indie Rock)"
        );

        when(playlistRepository.findByName("Test Playlist")).thenReturn(Optional.of(testPlaylist));
        when(aiRecommendationService.getRecommendations(anyList(), anyList()))
                .thenReturn(aiRecommendations);

        // Act & Assert
        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("ai"))
                .andExpect(jsonPath("$.recommendations").isArray())
                .andExpect(jsonPath("$.recommendations[0]").value("The Weeknd - Blinding Lights (Synthwave)"));
    }

    /**
     * TEST 2: Endpoint retorna fallback cuando la IA falla (TIMEOUT)
     * CASO CRÍTICO: AI timeout → fallback automático
     */
    @Test
    void testRecommendations_AITimeout_UseFallback() throws Exception {
        // Arrange
        when(playlistRepository.findByName("Test Playlist")).thenReturn(Optional.of(testPlaylist));
        when(aiRecommendationService.getRecommendations(anyList(), anyList()))
                .thenThrow(new AiServiceException("Request timeout",
                        AiServiceException.AiErrorType.TIMEOUT));

        // Act & Assert
        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // 200, no 503
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.reason").value(org.hamcrest.Matchers.containsString("timed out")))
                .andExpect(jsonPath("$.recommendations").isArray())
                .andExpect(jsonPath("$.recommendations.length()").value(5)); // default recomendations
    }

    /**
     * TEST 3: Endpoint retorna fallback cuando la IA falla (API KEY INVÁLIDA)
     * CASO CRÍTICO: API key inválida → fallback, no error 500
     */
    @Test
    void testRecommendations_InvalidAPIKey_UseFallback() throws Exception {
        // Arrange
        when(playlistRepository.findByName("Test Playlist")).thenReturn(Optional.of(testPlaylist));
        when(aiRecommendationService.getRecommendations(anyList(), anyList()))
                .thenThrow(new AiServiceException("Invalid API key",
                        AiServiceException.AiErrorType.INVALID_API_KEY));

        // Act & Assert
        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.reason").value(org.hamcrest.Matchers.containsString("credentials invalid")));
    }

    /**
     * TEST 4: Playlist no existe → 404
     */
    @Test
    void testRecommendations_PlaylistNotFound() throws Exception {
        when(playlistRepository.findByName("NonExistent")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/lists/NonExistent/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Playlist not found"));
    }

    /**
     * TEST 5: Sin token JWT → 403 Forbidden
     */
    @Test
    void testRecommendations_NoJWT_Forbidden() throws Exception {
        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    /**
     * TEST 6: Playlist vacía → fallback
     */
    @Test
    void testRecommendations_EmptyPlaylist_UseFallback() throws Exception {
        Playlist emptyPlaylist = Playlist.builder()
                .id(2L)
                .name("Empty Playlist")
                .songs(new HashSet<>())
                .build();

        when(playlistRepository.findByName("Empty Playlist")).thenReturn(Optional.of(emptyPlaylist));

        mockMvc.perform(get("/api/lists/Empty Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.reason").value("Playlist is empty"));
    }

    /**
     * TEST 7: Respuesta inválida de IA (JSON malformado) → fallback
     */
    @Test
    void testRecommendations_InvalidResponse_UseFallback() throws Exception {
        when(playlistRepository.findByName("Test Playlist")).thenReturn(Optional.of(testPlaylist));
        when(aiRecommendationService.getRecommendations(anyList(), anyList()))
                .thenThrow(new AiServiceException("Invalid response format",
                        AiServiceException.AiErrorType.INVALID_RESPONSE));

        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.reason").value(org.hamcrest.Matchers.containsString("malformed")));
    }

    /**
     * TEST 8: Servicio indisponible (5xx) → fallback
     */
    @Test
    void testRecommendations_ServiceUnavailable_UseFallback() throws Exception {
        when(playlistRepository.findByName("Test Playlist")).thenReturn(Optional.of(testPlaylist));
        when(aiRecommendationService.getRecommendations(anyList(), anyList()))
                .thenThrow(new AiServiceException("Service temporarily unavailable",
                        AiServiceException.AiErrorType.SERVICE_UNAVAILABLE));

        mockMvc.perform(get("/api/lists/Test Playlist/recommendations")
                .header("Authorization", "Bearer valid-jwt-token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.source").value("fallback"))
                .andExpect(jsonPath("$.reason").value(org.hamcrest.Matchers.containsString("unavailable")));
    }
}
