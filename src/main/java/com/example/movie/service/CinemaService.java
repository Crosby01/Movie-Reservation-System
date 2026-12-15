
package com.example.movie.service;

import com.example.movie.dto.request.CinemaRequest;
import com.example.movie.dto.response.CinemaResponse;
import com.example.movie.entity.Cinema;
import com.example.movie.repository.AuditoriumRepository;
import com.example.movie.repository.CinemaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class CinemaService {

    private final CinemaRepository cinemaRepository;
    private final AuditoriumRepository auditoriumRepository;

    @Transactional
    public CinemaResponse createCinema(CinemaRequest request) {

        if (cinemaRepository.count() > 0) {
            throw new IllegalStateException(
                    "A cinema already exists in this system");
        }

        Cinema cinema = new Cinema();
        cinema.setName(request.name().trim());
        cinema.setAddress(request.address().trim());

        try {
            return mapToResponse(cinemaRepository.saveAndFlush(cinema));
        } catch (DataIntegrityViolationException exception) {
            throw new IllegalStateException(
                    "A cinema already exists in this system");
        }
    }

    @Transactional(readOnly = true)
    public List<CinemaResponse> getAllCinemas() {

        return cinemaRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CinemaResponse getCinemaById(Long id) {

        Cinema cinema = findCinemaById(id);

        return mapToResponse(cinema);
    }

    @Transactional
    public CinemaResponse updateCinema(
            Long id,
            CinemaRequest request) {

        Cinema cinema = findCinemaById(id);

        cinema.setName(request.name().trim());
        cinema.setAddress(request.address().trim());

        return mapToResponse(cinemaRepository.save(cinema));
    }

    @Transactional
    public void deleteCinema(Long id) {

        Cinema cinema = findCinemaById(id);

        if (auditoriumRepository.existsByCinemaId(id)) {
            throw new IllegalStateException(
                    "Cannot delete a cinema that has auditoriums");
        }

        cinemaRepository.delete(cinema);
    }

    private Cinema findCinemaById(Long id) {

        return cinemaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Cinema not found with ID: " + id));
    }

    private CinemaResponse mapToResponse(Cinema cinema) {

        return new CinemaResponse(
                cinema.getId(),
                cinema.getName(),
                cinema.getAddress(),
                cinema.getCreatedAt(),
                cinema.getUpdatedAt());
    }
}
