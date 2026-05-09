package com.example.moviedashboard.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReviewRequest {

    @NotBlank(message = "Reviewer name is required")
    @Size(max = 100)
    private String reviewerName;

    @Size(max = 1000)
    private String comment;

    @NotNull
    @Min(value = 1, message = "Score must be at least 1")
    @Max(value = 10, message = "Score must be at most 10")
    private Integer score;
}
