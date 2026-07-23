package com.spotify.playlist.service;

import com.spotify.playlist.dto.PlaylistRecommendationRequest;
import com.spotify.playlist.dto.PlaylistRecommendationResponse;
import com.spotify.playlist.exception.AiServiceException;
import java.util.List;

public interface AiRecommendationService {
    PlaylistRecommendationResponse getRecommendations(PlaylistRecommendationRequest request);
    
    List<String> getRecommendations(List<String> genres, List<String> songTitles) throws AiServiceException;
}
