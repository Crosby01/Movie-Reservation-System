
package com.example.movie.service;

import com.example.movie.dto.request.ShowtimeRequest;
import com.example.movie.dto.response.ShowtimeResponse;
import com.example.movie.entity.Auditorium;
import com.example.movie.entity.Movie;
import com.example.movie.entity.Showtime;
import com.example.movie.entity.ShowtimeStatus;
import com.example.movie.repository.AuditoriumRepository;
import com.example.movie.repository.MovieRepository;
import com.example.movie.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional
public class ShowtimeService {

    private final ShowtimeRepository showtimeRepository;
    private final MovieRepository movieRepository;
    private final AuditoriumRepository auditoriumRepository;

    public ShowtimeResponse createShowtime(ShowtimeRequest request) {

        Movie movie = findMovie(request.movieId());
        Auditorium auditorium = findAuditorium(request.auditoriumId());

        validateShowtime(request);

        if (!auditorium.isActive()) {
            throw new IllegalStateException(
                    "Cannot schedule a screening in an inactive auditorium");
        }

        checkForScheduleConflict(
                auditorium.getId(),
                request.startsAt(),
                request.endsAt());

        Showtime showtime = new Showtime();
        showtime.setMovie(movie);
        showtime.setAuditorium(auditorium);
        showtime.setStartsAt(request.startsAt());
        showtime.setEndsAt(request.endsAt());
        showtime.setTicketPrice(request.ticketPrice());
        showtime.setStatus(ShowtimeStatus.SCHEDULED);

        return toResponse(showtimeRepository.saveAndFlush(showtime));
    }

    @Transactional(readOnly = true)
    public ShowtimeResponse getShowtimeById(Long id) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Showtime not found"));

        return toResponse(showtime);
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> getAllShowtimes() {

        return showtimeRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> getShowtimesByMovie(Long movieId) {

        if (!movieRepository.existsById(movieId)) {
            throw new NoSuchElementException("Movie not found");
        }

        return showtimeRepository.findByMovieId(movieId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> getShowtimesByAuditorium(
            Long auditoriumId) {

        if (!auditoriumRepository.existsById(auditoriumId)) {
            throw new NoSuchElementException("Auditorium not found");
        }

        return showtimeRepository.findByAuditoriumId(auditoriumId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ShowtimeResponse updateShowtime(
            Long id,
            ShowtimeRequest request) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Showtime not found"));

        if (showtime.getStatus() != ShowtimeStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled showtimes can be updated");
        }

        Movie movie = findMovie(request.movieId());
        Auditorium auditorium = findAuditorium(request.auditoriumId());

        validateShowtime(request);

        if (!auditorium.isActive()) {
            throw new IllegalStateException(
                    "Cannot schedule a screening in an inactive auditorium");
        }

        checkForScheduleConflict(
                auditorium.getId(),
                request.startsAt(),
                request.endsAt(),
                id);

        showtime.setMovie(movie);
        showtime.setAuditorium(auditorium);
        showtime.setStartsAt(request.startsAt());
        showtime.setEndsAt(request.endsAt());
        showtime.setTicketPrice(request.ticketPrice());

        return toResponse(showtimeRepository.saveAndFlush(showtime));
    }

    public ShowtimeResponse cancelShowtime(Long id) {

        Showtime showtime = showtimeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Showtime not found"));

        if (showtime.getStatus() != ShowtimeStatus.SCHEDULED) {
            throw new IllegalStateException(
                    "Only scheduled showtimes can be cancelled");
        }

        showtime.setStatus(ShowtimeStatus.CANCELLED);

        return toResponse(showtimeRepository.save(showtime));
    }

    private Movie findMovie(Long movieId) {

        return movieRepository.findById(movieId)
                .orElseThrow(() -> new NoSuchElementException("Movie not found"));
    }

    private Auditorium findAuditorium(Long auditoriumId) {

        return auditoriumRepository.findById(auditoriumId)
                .orElseThrow(() -> new NoSuchElementException("Auditorium not found"));
    }

    private void validateShowtime(ShowtimeRequest request) {

        if (!request.startsAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException(
                    "Showtime must start in the future");
        }

        if (!request.endsAt().isAfter(request.startsAt())) {
            throw new IllegalArgumentException(
                    "Showtime end time must be after start time");
        }

        if (request.ticketPrice().signum() < 0) {
            throw new IllegalArgumentException(
                    "Ticket price cannot be negative");
        }
    }

    private void checkForScheduleConflict(
            Long auditoriumId,
            Instant startsAt,
            Instant endsAt) {

        boolean conflict = showtimeRepository
                .existsByAuditoriumIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(
                        auditoriumId,
                        ShowtimeStatus.SCHEDULED,
                        endsAt,
                        startsAt);

        if (conflict) {
            throw new IllegalStateException(
                    "This auditorium already has an overlapping screening");
        }
    }

    private void checkForScheduleConflict(
            Long auditoriumId,
            Instant startsAt,
            Instant endsAt,
            Long showtimeId) {

        boolean conflict = showtimeRepository
                .existsByAuditoriumIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThanAndIdNot(
                        auditoriumId,
                        ShowtimeStatus.SCHEDULED,
                        endsAt,
                        startsAt,
                        showtimeId);

        if (conflict) {
            throw new IllegalStateException(
                    "This auditorium already has an overlapping screening");
        }
    }

    private ShowtimeResponse toResponse(Showtime showtime) {

        return new ShowtimeResponse(
                showtime.getId(),
                showtime.getMovie().getId(),
                showtime.getMovie().getTitle(),
                showtime.getAuditorium().getId(),
                showtime.getAuditorium().getName(),
                showtime.getStartsAt(),
                showtime.getEndsAt(),
                showtime.getTicketPrice(),
                showtime.getStatus(),
                showtime.getCreatedAt(),
                showtime.getUpdatedAt());
    }
}
