package com.example.moviedashboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateGenreRequest {

    @NotBlank(message = "Genre name cannot be blank")
    @Size(max = 100)
    private String name;
}
