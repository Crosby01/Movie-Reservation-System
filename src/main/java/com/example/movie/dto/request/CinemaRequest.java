
package com.example.movie.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CinemaRequest(

        @NotBlank(message = "Cinema name is required") @Size(max = 150) String name,

        @NotBlank(message = "Cinema address is required") @Size(max = 500) String address

) {
}
