package com.example.moviedashboard.mapper;

import com.example.moviedashboard.dto.response.GenreResponse;
import com.example.moviedashboard.entity.Genre;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper {

    public GenreResponse toResponse(Genre genre) {
        if (genre == null) {
            return null;
        }
        return GenreResponse.builder()
                .id(genre.getId())
                .name(genre.getName())
                .build();
    }
}
