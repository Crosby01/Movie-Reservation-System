
package com.example.movie.repository;

import com.example.movie.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByAuditoriumId(Long auditoriumId);

    boolean existsByAuditoriumIdAndRowLabelIgnoreCaseAndSeatNumber(
            Long auditoriumId,
            String rowLabel,
            Integer seatNumber);
}
