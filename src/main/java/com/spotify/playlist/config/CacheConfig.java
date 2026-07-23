package com.spotify.playlist.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de caché para recomendaciones de playlists.
 * Implementa caché en memoria (futuro: Redis).
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Cache manager para recomendaciones.
     * Usa ConcurrentMapCacheManager (en memoria).
     * Futuro: cambiar a RedisCache para escalabilidad.
     *
     * @return cache manager configurado
     */
    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager("playlistRecommendations");
    }
}
