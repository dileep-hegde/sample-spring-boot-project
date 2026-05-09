package com.example.moviedashboard.service.impl;

import com.example.moviedashboard.dto.request.CreateMovieRequest;
import com.example.moviedashboard.dto.request.UpdateMovieRequest;
import com.example.moviedashboard.dto.response.MovieResponse;
import com.example.moviedashboard.entity.Genre;
import com.example.moviedashboard.entity.Movie;
import com.example.moviedashboard.exception.BadRequestException;
import com.example.moviedashboard.exception.ResourceNotFoundException;
import com.example.moviedashboard.mapper.MovieMapper;
import com.example.moviedashboard.repository.GenreRepository;
import com.example.moviedashboard.repository.MovieRepository;
import com.example.moviedashboard.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final MovieMapper movieMapper;

    @Override
    public MovieResponse create(CreateMovieRequest request) {
        if (movieRepository.existsByTitleIgnoreCase(request.getTitle())) {
            throw new BadRequestException("Movie with title '" + request.getTitle() + "' already exists");
        }
        Movie movie = movieMapper.toEntity(request);
        movie.setGenres(resolveGenres(request.getGenreIds()));
        Movie saved = movieRepository.save(movie);
        return movieMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponse getById(Long id) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Movie", id));
        return movieMapper.toResponse(movie);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovieResponse> getAll(Pageable pageable) {
        return movieRepository.findAll(pageable).map(movieMapper::toResponse);
    }

    @Override
    public MovieResponse update(Long id, UpdateMovieRequest request) {
        Movie movie = movieRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Movie", id));
        movieMapper.updateEntity(movie, request);
        movie.setGenres(resolveGenres(request.getGenreIds()));
        return movieMapper.toResponse(movieRepository.save(movie));
    }

    @Override
    public void delete(Long id) {
        if (!movieRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Movie", id);
        }
        movieRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovieResponse> getTopRated(int minRating, Pageable pageable) {
        return movieRepository.findByMinimumRating(minRating, pageable)
                .map(movieMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> getReleasedAfter(int year) {
        return movieRepository.findReleasedAfter(year).stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    private Set<Genre> resolveGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new LinkedHashSet<>();
        }
        List<Genre> found = genreRepository.findAllById(genreIds);
        if (found.size() != genreIds.size()) {
            throw new BadRequestException("One or more genre ids are invalid");
        }
        return new LinkedHashSet<>(found);
    }
}
