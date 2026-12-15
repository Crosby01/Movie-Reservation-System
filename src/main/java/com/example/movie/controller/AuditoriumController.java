
package com.example.movie.controller;

import com.example.movie.dto.request.AuditoriumRequest;
import com.example.movie.dto.response.AuditoriumResponse;
import com.example.movie.service.AuditoriumService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auditoriums")
@RequiredArgsConstructor
public class AuditoriumController {

    private final AuditoriumService auditoriumService;

    @PostMapping
    public ResponseEntity<AuditoriumResponse> createAuditorium(
            @Valid @RequestBody AuditoriumRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(auditoriumService.createAuditorium(request));
    }

    @GetMapping("/cinema/{cinemaId}")
    public ResponseEntity<List<AuditoriumResponse>> getAuditoriumsByCinema(@PathVariable Long cinemaId) {

        return ResponseEntity.ok(
                auditoriumService.getAuditoriumsByCinema(cinemaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditoriumResponse> getAuditoriumById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                auditoriumService.getAuditoriumById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuditoriumResponse> updateAuditorium(
            @PathVariable Long id,
            @Valid @RequestBody AuditoriumRequest request) {

        return ResponseEntity.ok(
                auditoriumService.updateAuditorium(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuditorium(
            @PathVariable Long id) {

        auditoriumService.deleteAuditorium(id);
        return ResponseEntity.noContent().build();
    }
}
