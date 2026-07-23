package com.spotify.playlist.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlaylistRecommendationResponse {
    private List<String> recommendations;
    private String source; // "ai" o "fallback"
    private String reason;
}
