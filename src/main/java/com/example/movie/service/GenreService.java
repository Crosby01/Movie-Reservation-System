
package com.example.movie.service;

import com.example.movie.dto.request.GenreRequest;
import com.example.movie.dto.response.GenreResponse;
import com.example.movie.entity.Genre;
import com.example.movie.repository.GenreRepository;
import com.example.movie.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;

    @Transactional
    public GenreResponse createGenre(GenreRequest request) {

        String name = request.name().trim();

        if (genreRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "A genre with this name already exists");
        }

        Genre genre = new Genre();
        genre.setName(name);

        Genre savedGenre = genreRepository.save(genre);

        return mapToResponse(savedGenre);
    }

    @Transactional(readOnly = true)
    public List<GenreResponse> getAllGenres() {

        return genreRepository.findAll(
                Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GenreResponse getGenreById(Long id) {

        Genre genre = findGenreById(id);

        return mapToResponse(genre);
    }

    @Transactional
    public GenreResponse updateGenre(Long id, GenreRequest request) {

        Genre genre = findGenreById(id);

        String name = request.name().trim();

        genreRepository.findByNameIgnoreCase(name)
                .ifPresent(existingGenre -> {
                    if (!existingGenre.getId().equals(id)) {
                        throw new IllegalArgumentException(
                                "A genre with this name already exists");
                    }
                });

        genre.setName(name);

        Genre updatedGenre = genreRepository.save(genre);

        return mapToResponse(updatedGenre);
    }

    @Transactional
    public void deleteGenre(Long id) {

        Genre genre = findGenreById(id);

        if (movieRepository.existsByGenres_Id(id)) {
            throw new IllegalStateException(
                    "Cannot delete a genre assigned to one or more movies");
        }

        genreRepository.delete(genre);
    }

    private Genre findGenreById(Long id) {

        return genreRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Genre not found with ID: " + id));
    }

    private GenreResponse mapToResponse(Genre genre) {

        return new GenreResponse(
                genre.getId(),
                genre.getName(),
                genre.getCreatedAt());
    }
}
