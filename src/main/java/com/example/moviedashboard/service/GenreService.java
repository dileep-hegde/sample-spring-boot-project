package com.example.moviedashboard.service;

import com.example.moviedashboard.dto.request.CreateGenreRequest;
import com.example.moviedashboard.dto.response.GenreResponse;

import java.util.List;

public interface GenreService {

    GenreResponse create(CreateGenreRequest request);

    GenreResponse getById(Long id);

    List<GenreResponse> getAll();

    void delete(Long id);
}
