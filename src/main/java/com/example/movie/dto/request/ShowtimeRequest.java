
package com.example.movie.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;
import java.time.Instant;

public record ShowtimeRequest(

        @NotNull(message = "Movie ID is required") Long movieId,

        @NotNull(message = "Auditorium ID is required") Long auditoriumId,

        @NotNull(message = "Start time is required") @Future(message = "Showtime must be scheduled in the future") Instant startsAt,

        @NotNull(message = "End time is required") @Future(message = "End time must be in the future") Instant endsAt,

        @NotNull(message = "Ticket price is required") @DecimalMin(value = "0.00", message = "Ticket price cannot be negative") @Digits(integer = 10, fraction = 2, message = "Ticket price must have at most 2 decimal places") BigDecimal ticketPrice

) {
}
