package com.example.movie.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenreRequest(

        @NotBlank(message = "Genre name is required") @Size(max = 100, message = "Genre name cannot exceed 100 characters") String name

) {
}
