package com.example.moviedashboard.service;

import com.example.moviedashboard.dto.request.CreateReviewRequest;
import com.example.moviedashboard.dto.response.ReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReviewService {

    ReviewResponse addReview(Long movieId, CreateReviewRequest request);

    Page<ReviewResponse> getReviewsForMovie(Long movieId, Pageable pageable);

    void delete(Long id);
}
