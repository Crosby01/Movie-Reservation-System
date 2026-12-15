
package com.example.movie.dto.response;

import java.time.Instant;

public record CinemaResponse(
        Long id,
        String name,
        String address,
        Instant createdAt,
        Instant updatedAt) {
}
