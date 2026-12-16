
package com.example.movie.dto.request;

import com.example.movie.entity.SeatType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SeatRequest(

        @NotNull(message = "Auditorium ID is required") Long auditoriumId,

        @NotBlank(message = "Row label is required") @Size(max = 5, message = "Row label cannot exceed 5 characters") String rowLabel,

        @NotNull(message = "Seat number is required") @Min(value = 1, message = "Seat number must be greater than 0") @Max(value = 100, message = "Seat number cannot exceed 100") Integer seatNumber,

        @NotNull(message = "Seat type is required") SeatType seatType

) {
}
