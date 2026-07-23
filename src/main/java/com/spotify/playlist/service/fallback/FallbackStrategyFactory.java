package com.spotify.playlist.service.fallback;

import com.spotify.playlist.service.PlaylistRecommendationResponse;
import com.spotify.playlist.exception.AiServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Factory que retorna la estrategia de fallback apropiada según el tipo de error.
 * Implementa Strategy pattern para OpenClosed principle.
 */
@Slf4j
@Component
public class FallbackStrategyFactory {

    private static final List<String> DEFAULT_RECOMMENDATIONS = List.of(
            "The Weeknd - Blinding Lights (Synthwave)",
            "Dua Lipa - Levitating (Pop)",
            "Arctic Monkeys - Do I Wanna Know? (Indie Rock)",
            "Tame Impala - Elephant (Psychedelic Rock)",
            "SZA - Good Days (R&B)"
    );

    private final Map<AiServiceException.AiErrorType, FallbackStrategy> strategies;

    public FallbackStrategyFactory() {
        this.strategies = new HashMap<>();
        initializeStrategies();
    }

    private void initializeStrategies() {
        strategies.put(AiServiceException.AiErrorType.TIMEOUT,
                exception -> PlaylistRecommendationResponse.builder()
                        .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                        .source("fallback")
                        .reason("AI service timed out (10s limit)")
                        .build());

        strategies.put(AiServiceException.AiErrorType.INVALID_API_KEY,
                exception -> {
                    log.error("AI API key is invalid or not configured");
                    return PlaylistRecommendationResponse.builder()
                            .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                            .source("fallback")
                            .reason("AI credentials invalid (check configuration)")
                            .build();
                });

        strategies.put(AiServiceException.AiErrorType.RATE_LIMIT,
                exception -> PlaylistRecommendationResponse.builder()
                        .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                        .source("fallback")
                        .reason("AI rate limit exceeded (try again later)")
                        .build());

        strategies.put(AiServiceException.AiErrorType.INVALID_RESPONSE,
                exception -> {
                    log.error("AI returned invalid response: {}", exception.getMessage());
                    return PlaylistRecommendationResponse.builder()
                            .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                            .source("fallback")
                            .reason("AI response was malformed")
                            .build();
                });

        strategies.put(AiServiceException.AiErrorType.SERVICE_UNAVAILABLE,
                exception -> PlaylistRecommendationResponse.builder()
                        .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                        .source("fallback")
                        .reason("AI service is currently unavailable")
                        .build());

        strategies.put(AiServiceException.AiErrorType.UNKNOWN,
                exception -> {
                    log.error("Unknown AI service error: {}", exception.getMessage());
                    return PlaylistRecommendationResponse.builder()
                            .recommendations(new java.util.ArrayList<>(DEFAULT_RECOMMENDATIONS))
                            .source("fallback")
                            .reason("AI service error: " + exception.getMessage())
                            .build();
                });
    }

    /**
     * Obtiene la estrategia apropiada para el tipo de error.
     * @param errorType tipo de error de IA
     * @return estrategia correspondiente o estrategia UNKNOWN por defecto
     */
    public FallbackStrategy getStrategy(AiServiceException.AiErrorType errorType) {
        return strategies.getOrDefault(errorType,
                strategies.get(AiServiceException.AiErrorType.UNKNOWN));
    }
}
