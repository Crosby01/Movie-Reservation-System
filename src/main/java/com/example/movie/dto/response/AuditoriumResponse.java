
package com.example.movie.dto.response;

import com.example.movie.entity.ScreenType;

import java.time.Instant;

public record AuditoriumResponse(
        Long id,
        Long cinemaId,
        String name,
        ScreenType screenType,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
