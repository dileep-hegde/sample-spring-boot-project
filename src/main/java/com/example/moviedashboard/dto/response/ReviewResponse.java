package com.example.moviedashboard.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewResponse {
    private Long id;
    private String reviewerName;
    private String comment;
    private Integer score;
    private Long movieId;
}
