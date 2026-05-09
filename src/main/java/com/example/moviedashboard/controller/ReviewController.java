package com.example.moviedashboard.controller;

import com.example.moviedashboard.dto.request.CreateReviewRequest;
import com.example.moviedashboard.dto.response.PageResponse;
import com.example.moviedashboard.dto.response.ReviewResponse;
import com.example.moviedashboard.service.ReviewService;
import com.example.moviedashboard.util.ApiConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping(ApiConstants.MOVIES + "/{movieId}/reviews")
    public ResponseEntity<ReviewResponse> addReview(@PathVariable Long movieId,
                                                    @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(movieId, request));
    }

    @GetMapping(ApiConstants.MOVIES + "/{movieId}/reviews")
    public ResponseEntity<PageResponse<ReviewResponse>> getReviews(
            @PathVariable Long movieId,
            @RequestParam(defaultValue = ApiConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = ApiConstants.DEFAULT_SIZE) int size,
            @RequestParam(defaultValue = "score") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(PageResponse.from(reviewService.getReviewsForMovie(movieId, pageable)));
    }

    @DeleteMapping(ApiConstants.REVIEWS + "/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
