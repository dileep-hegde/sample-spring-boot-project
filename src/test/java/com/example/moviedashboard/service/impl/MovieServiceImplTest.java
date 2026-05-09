package com.example.moviedashboard.service.impl;

import com.example.moviedashboard.dto.request.CreateMovieRequest;
import com.example.moviedashboard.dto.response.MovieResponse;
import com.example.moviedashboard.entity.Genre;
import com.example.moviedashboard.entity.Movie;
import com.example.moviedashboard.exception.BadRequestException;
import com.example.moviedashboard.exception.ResourceNotFoundException;
import com.example.moviedashboard.mapper.GenreMapper;
import com.example.moviedashboard.mapper.MovieMapper;
import com.example.moviedashboard.mapper.ReviewMapper;
import com.example.moviedashboard.repository.GenreRepository;
import com.example.moviedashboard.repository.MovieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceImplTest {

    @Mock
    private MovieRepository movieRepository;

    @Mock
    private GenreRepository genreRepository;

    private MovieServiceImpl movieService;

    @BeforeEach
    void setUp() {
        MovieMapper movieMapper = new MovieMapper(new GenreMapper(), new ReviewMapper());
        movieService = new MovieServiceImpl(movieRepository, genreRepository, movieMapper);
    }

    @Test
    @DisplayName("create() persists a movie and returns mapped response")
    void create_success() {
        CreateMovieRequest request = CreateMovieRequest.builder()
                .title("Inception")
                .description("Sci-fi")
                .releaseYear(2010)
                .durationMinutes(148)
                .rating(9)
                .language("English")
                .genreIds(Set.of(1L))
                .build();

        Genre genre = Genre.builder().id(1L).name("Sci-Fi").build();
        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(false);
        when(genreRepository.findAllById(Set.of(1L))).thenReturn(List.of(genre));
        when(movieRepository.save(any(Movie.class))).thenAnswer(inv -> {
            Movie m = inv.getArgument(0);
            m.setId(42L);
            m.setCreatedAt(LocalDateTime.now());
            return m;
        });

        MovieResponse response = movieService.create(request);

        assertThat(response.getId()).isEqualTo(42L);
        assertThat(response.getTitle()).isEqualTo("Inception");
        assertThat(response.getGenres()).hasSize(1);
        assertThat(response.getGenres().get(0).getName()).isEqualTo("Sci-Fi");
        verify(movieRepository).save(any(Movie.class));
    }

    @Test
    @DisplayName("create() throws BadRequestException when title already exists")
    void create_duplicateTitle_throws() {
        CreateMovieRequest request = CreateMovieRequest.builder()
                .title("Inception")
                .releaseYear(2010)
                .durationMinutes(148)
                .rating(9)
                .language("English")
                .build();

        when(movieRepository.existsByTitleIgnoreCase("Inception")).thenReturn(true);

        assertThatThrownBy(() -> movieService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already exists");

        verify(movieRepository, never()).save(any());
    }

    @Test
    @DisplayName("create() throws BadRequestException when a genre id does not exist")
    void create_invalidGenreId_throws() {
        CreateMovieRequest request = CreateMovieRequest.builder()
                .title("New Movie")
                .releaseYear(2020)
                .durationMinutes(120)
                .rating(7)
                .language("English")
                .genreIds(Set.of(1L, 99L))
                .build();

        when(movieRepository.existsByTitleIgnoreCase("New Movie")).thenReturn(false);
        when(genreRepository.findAllById(Set.of(1L, 99L)))
                .thenReturn(List.of(Genre.builder().id(1L).name("Sci-Fi").build()));

        assertThatThrownBy(() -> movieService.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("genre");
    }

    @Test
    @DisplayName("getById() returns mapped movie when found")
    void getById_success() {
        Movie movie = Movie.builder()
                .id(1L)
                .title("Inception")
                .description("Sci-fi")
                .releaseYear(2010)
                .durationMinutes(148)
                .rating(9)
                .language("English")
                .createdAt(LocalDateTime.now())
                .build();
        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));

        MovieResponse response = movieService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Inception");
    }

    @Test
    @DisplayName("getById() throws ResourceNotFoundException when missing")
    void getById_notFound_throws() {
        when(movieRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> movieService.getById(404L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Movie")
                .hasMessageContaining("404");
    }

    @Test
    @DisplayName("delete() throws ResourceNotFoundException when id missing")
    void delete_notFound_throws() {
        when(movieRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> movieService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(movieRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete() removes movie when present")
    void delete_success() {
        when(movieRepository.existsById(1L)).thenReturn(true);

        movieService.delete(1L);

        verify(movieRepository).deleteById(1L);
    }
}
