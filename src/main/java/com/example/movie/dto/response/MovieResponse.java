package com.example.movie.dto.response;

import com.example.movie.entity.MovieStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

@Getter
@AllArgsConstructor
public class MovieResponse {

    private Long id;
    private String title;
    private String synopsis;
    private Integer durationMinutes;
    private LocalDate releaseDate;
    private String posterUrl;
    private MovieStatus status;
    private Set<GenreSummary> genres;
    private Instant createdAt;
    private Instant updatedAt;

    @Getter
    @AllArgsConstructor
    public static class GenreSummary {
        private Long id;
        private String name;
    }
}