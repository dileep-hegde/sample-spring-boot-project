package com.example.moviedashboard.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Year;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateMovieRequest {

    @NotBlank(message = "Title cannot be blank")
    @Size(max = 200, message = "Title must be at most 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotNull(message = "Release year is required")
    @Min(value = 1888, message = "Release year must be 1888 or later")
    private Integer releaseYear;

    @NotNull(message = "Duration is required")
    @Positive(message = "Duration must be positive")
    private Integer durationMinutes;

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 10, message = "Rating must be at most 10")
    private Integer rating;

    @NotBlank(message = "Language is required")
    @Size(max = 50)
    private String language;

    private Set<Long> genreIds;

    @AssertTrue(message = "Release year cannot be in the future")
    public boolean isReleaseYearValid() {
        return releaseYear == null || releaseYear <= Year.now().getValue();
    }
}
