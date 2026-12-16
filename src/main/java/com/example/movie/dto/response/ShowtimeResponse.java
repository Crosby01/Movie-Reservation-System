
package com.example.movie.dto.response;

import com.example.movie.entity.ShowtimeStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record ShowtimeResponse(

        Long id,
        Long movieId,
        String movieTitle,
        Long auditoriumId,
        String auditoriumName,
        Instant startsAt,
        Instant endsAt,
        BigDecimal ticketPrice,
        ShowtimeStatus status,
        Instant createdAt,
        Instant updatedAt

) {
}
