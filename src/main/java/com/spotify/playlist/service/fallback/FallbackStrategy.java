package com.spotify.playlist.service.fallback;

import com.spotify.playlist.service.PlaylistRecommendationResponse;
import com.spotify.playlist.exception.AiServiceException;

/**
 * Estrategia de fallback cuando la IA falla.
 * Permite manejar diferentes tipos de error con diferentes respuestas.
 */
public interface FallbackStrategy {

    /**
     * Construye respuesta de fallback para este tipo de error.
     * @param exception la excepción de IA
     * @return respuesta de fallback con recomendaciones genéricas
     */
    PlaylistRecommendationResponse handle(AiServiceException exception);
}
