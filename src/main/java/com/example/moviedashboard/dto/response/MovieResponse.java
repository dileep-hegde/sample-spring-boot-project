package com.example.moviedashboard.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieResponse {
    private Long id;
    private String title;
    private String description;
    private Integer releaseYear;
    private Integer durationMinutes;
    private Integer rating;
    private String language;
    private LocalDateTime createdAt;
    private List<GenreResponse> genres;
    private List<ReviewResponse> reviews;
}
