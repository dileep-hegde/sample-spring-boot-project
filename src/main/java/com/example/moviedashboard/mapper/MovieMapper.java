package com.example.moviedashboard.mapper;

import com.example.moviedashboard.dto.request.CreateMovieRequest;
import com.example.moviedashboard.dto.request.UpdateMovieRequest;
import com.example.moviedashboard.dto.response.MovieResponse;
import com.example.moviedashboard.entity.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class MovieMapper {

    private final GenreMapper genreMapper;
    private final ReviewMapper reviewMapper;

    public Movie toEntity(CreateMovieRequest request) {
        return Movie.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .releaseYear(request.getReleaseYear())
                .durationMinutes(request.getDurationMinutes())
                .rating(request.getRating())
                .language(request.getLanguage())
                .build();
    }

    public void updateEntity(Movie movie, UpdateMovieRequest request) {
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setReleaseYear(request.getReleaseYear());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setRating(request.getRating());
        movie.setLanguage(request.getLanguage());
    }

    public MovieResponse toResponse(Movie movie) {
        if (movie == null) {
            return null;
        }
        Set<?> genres = movie.getGenres();
        Set<?> reviews = movie.getReviews();

        return MovieResponse.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .releaseYear(movie.getReleaseYear())
                .durationMinutes(movie.getDurationMinutes())
                .rating(movie.getRating())
                .language(movie.getLanguage())
                .createdAt(movie.getCreatedAt())
                .genres(genres == null ? List.of() : movie.getGenres().stream()
                        .sorted(Comparator.comparing(g -> g.getId() == null ? 0L : g.getId()))
                        .map(genreMapper::toResponse)
                        .toList())
                .reviews(reviews == null ? List.of() : movie.getReviews().stream()
                        .sorted(Comparator.comparing(r -> r.getId() == null ? 0L : r.getId()))
                        .map(reviewMapper::toResponse)
                        .toList())
                .build();
    }
}
