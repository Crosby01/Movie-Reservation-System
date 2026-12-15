
package com.example.movie.controller;

import com.example.movie.dto.request.CinemaRequest;
import com.example.movie.dto.response.CinemaResponse;
import com.example.movie.service.CinemaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    @PostMapping
    public ResponseEntity<CinemaResponse> createCinema(
            @Valid @RequestBody CinemaRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cinemaService.createCinema(request));
    }

    @GetMapping
    public ResponseEntity<List<CinemaResponse>> getAllCinemas() {
        return ResponseEntity.ok(cinemaService.getAllCinemas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CinemaResponse> getCinemaById(
            @PathVariable Long id) {

        return ResponseEntity.ok(cinemaService.getCinemaById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CinemaResponse> updateCinema(
            @PathVariable Long id,
            @Valid @RequestBody CinemaRequest request) {

        return ResponseEntity.ok(
                cinemaService.updateCinema(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCinema(
            @PathVariable Long id) {

        cinemaService.deleteCinema(id);
        return ResponseEntity.noContent().build();
    }
}
