
package com.example.movie.repository;

import com.example.movie.entity.Showtime;
import com.example.movie.entity.ShowtimeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    List<Showtime> findByMovieId(Long movieId);

    List<Showtime> findByAuditoriumId(Long auditoriumId);

    List<Showtime> findByStatus(ShowtimeStatus status);

    List<Showtime> findByMovieIdAndStatus(
            Long movieId,
            ShowtimeStatus status);

    List<Showtime> findByStartsAtBetween(
            Instant start,
            Instant end);

    boolean existsByAuditoriumIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThan(
            Long auditoriumId,
            ShowtimeStatus status,
            Instant proposedEnd,
            Instant proposedStart);

            boolean existsByAuditoriumIdAndStatusAndStartsAtLessThanAndEndsAtGreaterThanAndIdNot(
            Long auditoriumId,
            ShowtimeStatus status,
            Instant proposedEnd,
            Instant proposedStart,
            Long showtimeId);
}
