package com.example.movie.repository;

import com.example.movie.entity.Movie;
import com.example.movie.entity.MovieStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByStatus(MovieStatus status);

    List<Movie> findByTitleContainingIgnoreCase(String title);

    boolean existsByTitleIgnoreCase(String title);

    boolean existsByGenres_Id(Long genreId);
}