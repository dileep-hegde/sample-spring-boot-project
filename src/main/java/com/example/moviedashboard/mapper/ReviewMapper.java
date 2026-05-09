package com.example.moviedashboard.mapper;

import com.example.moviedashboard.dto.request.CreateReviewRequest;
import com.example.moviedashboard.dto.response.ReviewResponse;
import com.example.moviedashboard.entity.Movie;
import com.example.moviedashboard.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    public Review toEntity(CreateReviewRequest request, Movie movie) {
        return Review.builder()
                .reviewerName(request.getReviewerName())
                .comment(request.getComment())
                .score(request.getScore())
                .movie(movie)
                .build();
    }

    public ReviewResponse toResponse(Review review) {
        if (review == null) {
            return null;
        }
        return ReviewResponse.builder()
                .id(review.getId())
                .reviewerName(review.getReviewerName())
                .comment(review.getComment())
                .score(review.getScore())
                .movieId(review.getMovie() != null ? review.getMovie().getId() : null)
                .build();
    }
}
