
package com.example.movie.dto.response;

import com.example.movie.entity.SeatType;

import java.time.Instant;

public record SeatResponse(
        Long id,
        Long auditoriumId,
        String rowLabel,
        Integer seatNumber,
        SeatType seatType,
        boolean active,
        Instant createdAt,
        Instant updatedAt) {
}
