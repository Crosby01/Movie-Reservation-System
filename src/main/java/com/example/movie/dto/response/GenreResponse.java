package com.example.movie.dto.response;

import java.time.Instant;

public record GenreResponse(
        Long id,
        String name,
        Instant createdAt) {
}
