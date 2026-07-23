package com.spotify.playlist.config;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.util.concurrent.RateLimiter;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * Rate limiting por usuario/IP.
 * Limita a 10 requests por minuto por cliente.
 */
@Configuration
public class RateLimitConfig {

    @Component
    public static class RateLimitService {

        private final LoadingCache<String, RateLimiter> limiters;

        public RateLimitService() {
            this.limiters = CacheBuilder.newBuilder()
                    .expireAfterAccess(10, TimeUnit.MINUTES)
                    .build(new CacheLoader<String, RateLimiter>() {
                        @Override
                        public RateLimiter load(String key) {
                            return RateLimiter.create(10.0); // 10 requests/min
                        }
                    });
        }

        /**
         * Verifica si el cliente puede hacer un request (rate limiting).
         *
         * @param clientId identificador del cliente (IP o username)
         * @return true si puede proceder, false si excedió el límite
         */
        public boolean allowRequest(String clientId) {
            try {
                RateLimiter rateLimiter = limiters.get(clientId);
                return rateLimiter.tryAcquire();
            } catch (ExecutionException e) {
                // Si falla, permitir el request (no bloquear por error de caché)
                return true;
            }
        }
    }
}
