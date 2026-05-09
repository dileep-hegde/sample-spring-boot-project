package com.example.moviedashboard.service.impl;

import com.example.moviedashboard.dto.request.CreateReviewRequest;
import com.example.moviedashboard.dto.response.ReviewResponse;
import com.example.moviedashboard.entity.Movie;
import com.example.moviedashboard.entity.Review;
import com.example.moviedashboard.exception.ResourceNotFoundException;
import com.example.moviedashboard.mapper.ReviewMapper;
import com.example.moviedashboard.repository.MovieRepository;
import com.example.moviedashboard.repository.ReviewRepository;
import com.example.moviedashboard.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final MovieRepository movieRepository;
    private final ReviewMapper reviewMapper;

    @Override
    public ReviewResponse addReview(Long movieId, CreateReviewRequest request) {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> ResourceNotFoundException.of("Movie", movieId));
        Review review = reviewMapper.toEntity(request, movie);
        return reviewMapper.toResponse(reviewRepository.save(review));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsForMovie(Long movieId, Pageable pageable) {
        if (!movieRepository.existsById(movieId)) {
            throw ResourceNotFoundException.of("Movie", movieId);
        }
        return reviewRepository.findByMovieId(movieId, pageable).map(reviewMapper::toResponse);
    }

    @Override
    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Review", id);
        }
        reviewRepository.deleteById(id);
    }
}
