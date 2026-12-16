
package com.example.movie.controller;

import com.example.movie.dto.request.ShowtimeRequest;
import com.example.movie.dto.response.ShowtimeResponse;
import com.example.movie.service.ShowtimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/showtimes")
@RequiredArgsConstructor
public class ShowtimeController {

    private final ShowtimeService showtimeService;

    // Create a showtime
    @PostMapping
    public ResponseEntity<ShowtimeResponse> createShowtime(
            @Valid @RequestBody ShowtimeRequest request) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(showtimeService.createShowtime(request));
    }

    // Get all showtimes
    @GetMapping
    public ResponseEntity<List<ShowtimeResponse>> getAllShowtimes() {
        return ResponseEntity.ok(
                showtimeService.getAllShowtimes());
    }

    // Get showtime by ID
    @GetMapping("/{id}")
    public ResponseEntity<ShowtimeResponse> getShowtimeById(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                showtimeService.getShowtimeById(id));
    }

    // Get showtimes for a particular movie
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<List<ShowtimeResponse>> getShowtimesByMovie(
            @PathVariable Long movieId) {
        return ResponseEntity.ok(
                showtimeService.getShowtimesByMovie(movieId));
    }

    // Get showtimes for a particular auditorium
    @GetMapping("/auditorium/{auditoriumId}")
    public ResponseEntity<List<ShowtimeResponse>> getShowtimesByAuditorium(
            @PathVariable Long auditoriumId) {
        return ResponseEntity.ok(
                showtimeService.getShowtimesByAuditorium(auditoriumId));
    }

    // Update a showtime
    @PutMapping("/{id}")
    public ResponseEntity<ShowtimeResponse> updateShowtime(
            @PathVariable Long id,
            @Valid @RequestBody ShowtimeRequest request) {
        return ResponseEntity.ok(
                showtimeService.updateShowtime(id, request));
    }

    // Cancel a showtime
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ShowtimeResponse> cancelShowtime(
            @PathVariable Long id) {
        return ResponseEntity.ok(
                showtimeService.cancelShowtime(id));
    }
}
