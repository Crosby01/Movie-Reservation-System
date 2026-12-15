
package com.example.movie.dto.request;

import com.example.movie.entity.ScreenType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AuditoriumRequest(

        @NotNull(message = "Cinema ID is required") Long cinemaId,

        @NotBlank(message = "Auditorium name is required") @Size(max = 100) String name,

        @NotNull(message = "Screen type is required") ScreenType screenType

) {
}
