package com.example.moviedashboard.service.impl;

import com.example.moviedashboard.dto.request.CreateReviewRequest;
import com.example.moviedashboard.dto.response.ReviewResponse;
import com.example.moviedashboard.entity.Movie;
import com.example.moviedashboard.entity.Review;
import com.example.moviedashboard.exception.ResourceNotFoundException;
import com.example.moviedashboard.mapper.ReviewMapper;
import com.example.moviedashboard.repository.MovieRepository;
import com.example.moviedashboard.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private MovieRepository movieRepository;

    private ReviewServiceImpl reviewService;

    @BeforeEach
    void setUp() {
        reviewService = new ReviewServiceImpl(reviewRepository, movieRepository, new ReviewMapper());
    }

    @Test
    void addReview_success() {
        Movie movie = Movie.builder().id(1L).title("Inception").build();
        CreateReviewRequest request = CreateReviewRequest.builder()
                .reviewerName("Alice")
                .comment("Excellent")
                .score(10)
                .build();

        when(movieRepository.findById(1L)).thenReturn(Optional.of(movie));
        when(reviewRepository.save(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        ReviewResponse response = reviewService.addReview(1L, request);

        assertThat(response.getId()).isEqualTo(100L);
        assertThat(response.getMovieId()).isEqualTo(1L);
        assertThat(response.getScore()).isEqualTo(10);
    }

    @Test
    void addReview_movieMissing_throws() {
        when(movieRepository.findById(99L)).thenReturn(Optional.empty());
        CreateReviewRequest request = CreateReviewRequest.builder()
                .reviewerName("Alice").score(8).build();

        assertThatThrownBy(() -> reviewService.addReview(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(reviewRepository, never()).save(any());
    }
}
