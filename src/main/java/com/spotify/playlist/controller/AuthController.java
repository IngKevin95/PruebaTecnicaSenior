package com.spotify.playlist.controller;

import com.spotify.playlist.security.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * POST /api/auth/login
     * Genera un token JWT. En producción, validaría credenciales.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");

        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Username is required"));
        }

        String token = jwtTokenProvider.generateToken(username);
        return ResponseEntity.ok(Map.of("token", token, "username", username));
    }

    /**
     * GET /api/auth/validate
     * Valida un token JWT.
     */
    @GetMapping("/validate")
    public ResponseEntity<?> validate(@RequestHeader(value = "Authorization", required = false) String bearerToken) {
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Invalid authorization header"));
        }

        String token = bearerToken.substring(7);
        boolean isValid = jwtTokenProvider.validateToken(token);

        if (!isValid) {
            return ResponseEntity.badRequest().body(
                    Map.of("error", "Token is invalid or expired"));
        }

        String username = jwtTokenProvider.getUsernameFromToken(token);
        return ResponseEntity.ok(Map.of("valid", true, "username", username));
    }
}
