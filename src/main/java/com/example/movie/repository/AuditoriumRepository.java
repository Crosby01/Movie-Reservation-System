
package com.example.movie.repository;

import com.example.movie.entity.Auditorium;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriumRepository
        extends JpaRepository<Auditorium, Long> {

    List<Auditorium> findByCinemaId(Long cinemaId);

    boolean existsByCinemaId(Long cinemaId);

    boolean existsByCinemaIdAndNameIgnoreCase(
            Long cinemaId,
            String name);
}
