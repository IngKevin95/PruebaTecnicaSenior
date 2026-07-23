package com.spotify.playlist.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PlaylistRecommendationResponse {
    @JsonProperty("recommendations")
    private List<String> recommendations;

    @JsonProperty("source")
    private String source;

    @JsonProperty("reason")
    private String reason;

    public PlaylistRecommendationResponse() {}

    public PlaylistRecommendationResponse(List<String> recommendations, String source, String reason) {
        this.recommendations = recommendations;
        this.source = source;
        this.reason = reason;
    }

    public List<String> getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
