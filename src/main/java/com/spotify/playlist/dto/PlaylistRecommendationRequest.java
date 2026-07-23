package com.spotify.playlist.dto;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PlaylistRecommendationRequest {
    @JsonProperty("genres")
    private List<String> genres;

    @JsonProperty("song_titles")
    private List<String> songTitles;

    public PlaylistRecommendationRequest() {}

    public PlaylistRecommendationRequest(List<String> genres, List<String> songTitles) {
        this.genres = genres;
        this.songTitles = songTitles;
    }

    public List<String> getGenres() {
        return genres;
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }

    public List<String> getSongTitles() {
        return songTitles;
    }

    public void setSongTitles(List<String> songTitles) {
        this.songTitles = songTitles;
    }
}
