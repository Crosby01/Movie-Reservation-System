package com.example.movie.service;

import com.example.movie.dto.request.MovieRequest;
import com.example.movie.dto.response.MovieResponse;
import com.example.movie.entity.Genre;
import com.example.movie.entity.Movie;
import com.example.movie.repository.GenreRepository;
import com.example.movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    @Transactional
    public MovieResponse createMovie(MovieRequest request) {

        Movie movie = new Movie();
        updateMovieFields(movie, request);

        Movie savedMovie = movieRepository.save(movie);

        return mapToResponse(savedMovie);
    }

    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        return mapToResponse(movie);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {

        return movieRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        updateMovieFields(movie, request);

        return mapToResponse(movieRepository.save(movie));
    }

    @Transactional
    public void deleteMovie(Long id) {

        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        movieRepository.delete(movie);
    }

    private void updateMovieFields(Movie movie, MovieRequest request) {

        movie.setTitle(request.getTitle().trim());
        movie.setSynopsis(request.getSynopsis());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setStatus(request.getStatus());

        Set<Long> genreIds = request.getGenreIds() == null
                ? Set.of()
                : request.getGenreIds();

        Set<Genre> genres = new HashSet<>(
                genreRepository.findAllById(genreIds));

        if (genres.size() != genreIds.size()) {
            throw new IllegalArgumentException(
                    "One or more genre IDs do not exist");
        }

        movie.setGenres(genres);
    }

    private MovieResponse mapToResponse(Movie movie) {

        Set<MovieResponse.GenreSummary> genres = movie.getGenres()
                .stream()
                .map(genre -> new MovieResponse.GenreSummary(
                        genre.getId(),
                        genre.getName()))
                .collect(Collectors.toSet());

        return new MovieResponse(
                movie.getId(),
                movie.getTitle(),
                movie.getSynopsis(),
                movie.getDurationMinutes(),
                movie.getReleaseDate(),
                movie.getPosterUrl(),
                movie.getStatus(),
                genres,
                movie.getCreatedAt(),
                movie.getUpdatedAt());
    }
}