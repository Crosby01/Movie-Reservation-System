
package com.example.movie.service;

import com.example.movie.dto.request.AuditoriumRequest;
import com.example.movie.dto.response.AuditoriumResponse;
import com.example.movie.entity.Auditorium;
import com.example.movie.entity.Cinema;
import com.example.movie.repository.AuditoriumRepository;
import com.example.movie.repository.CinemaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class AuditoriumService {

    private final AuditoriumRepository auditoriumRepository;
    private final CinemaRepository cinemaRepository;

    @Transactional
    public AuditoriumResponse createAuditorium(
            AuditoriumRequest request) {

        Cinema cinema = findCinemaById(request.cinemaId());

        String name = request.name().trim();

        if (auditoriumRepository.existsByCinemaIdAndNameIgnoreCase(
                cinema.getId(), name)) {

            throw new IllegalArgumentException(
                    "An auditorium with this name already exists");
        }

        Auditorium auditorium = new Auditorium();
        auditorium.setCinema(cinema);
        auditorium.setName(name);
        auditorium.setScreenType(request.screenType());

        Auditorium savedAuditorium = auditoriumRepository.save(auditorium);

        return mapToResponse(savedAuditorium);
    }

    @Transactional(readOnly = true)
    public List<AuditoriumResponse> getAuditoriumsByCinema(
            Long cinemaId) {

        findCinemaById(cinemaId);

        return auditoriumRepository.findByCinemaId(cinemaId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AuditoriumResponse getAuditoriumById(Long id) {

        Auditorium auditorium = findAuditoriumById(id);

        return mapToResponse(auditorium);
    }

    @Transactional
    public AuditoriumResponse updateAuditorium(
            Long id,
            AuditoriumRequest request) {

        Auditorium auditorium = findAuditoriumById(id);

        if (!auditorium.getCinema().getId()
                .equals(request.cinemaId())) {

            throw new IllegalArgumentException(
                    "An auditorium cannot be moved to another cinema");
        }

        String name = request.name().trim();

        if (auditoriumRepository.existsByCinemaIdAndNameIgnoreCase(
                request.cinemaId(), name)
                && !auditorium.getName().equalsIgnoreCase(name)) {

            throw new IllegalArgumentException(
                    "An auditorium with this name already exists");
        }

        auditorium.setName(name);
        auditorium.setScreenType(request.screenType());

        return mapToResponse(auditoriumRepository.save(auditorium));
    }

    @Transactional
    public void deleteAuditorium(Long id) {

        Auditorium auditorium = findAuditoriumById(id);

        auditoriumRepository.delete(auditorium);
    }

    private Cinema findCinemaById(Long id) {

        return cinemaRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Cinema not found with ID: " + id));
    }

    private Auditorium findAuditoriumById(Long id) {

        return auditoriumRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Auditorium not found with ID: " + id));
    }

    private AuditoriumResponse mapToResponse(
            Auditorium auditorium) {

        return new AuditoriumResponse(
                auditorium.getId(),
                auditorium.getCinema().getId(),
                auditorium.getName(),
                auditorium.getScreenType(),
                auditorium.isActive(),
                auditorium.getCreatedAt(),
                auditorium.getUpdatedAt());
    }
}
