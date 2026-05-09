package com.example.moviedashboard.service;

import com.example.moviedashboard.dto.request.CreateMovieRequest;
import com.example.moviedashboard.dto.request.UpdateMovieRequest;
import com.example.moviedashboard.dto.response.MovieResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MovieService {

    MovieResponse create(CreateMovieRequest request);

    MovieResponse getById(Long id);

    Page<MovieResponse> getAll(Pageable pageable);

    MovieResponse update(Long id, UpdateMovieRequest request);

    void delete(Long id);

    Page<MovieResponse> getTopRated(int minRating, Pageable pageable);

    List<MovieResponse> getReleasedAfter(int year);
}
