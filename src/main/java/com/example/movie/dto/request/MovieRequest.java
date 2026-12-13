package com.example.movie.dto.request;

import com.example.movie.entity.MovieStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
public class MovieRequest {

    @NotBlank(message = "Movie title is required")
    @Size(max = 255)
    private String title;

    private String synopsis;

    @NotNull(message = "Movie duration is required")
    @Positive(message = "Movie duration must be greater than zero")
    private Integer durationMinutes;

    private LocalDate releaseDate;

    @Size(max = 1000)
    private String posterUrl;

    @NotNull(message = "Movie status is required")
    private MovieStatus status;

    private Set<@Positive Long> genreIds;
}