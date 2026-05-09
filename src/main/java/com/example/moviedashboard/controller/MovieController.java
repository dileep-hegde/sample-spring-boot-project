package com.example.moviedashboard.controller;

import com.example.moviedashboard.dto.request.CreateMovieRequest;
import com.example.moviedashboard.dto.request.UpdateMovieRequest;
import com.example.moviedashboard.dto.response.MovieResponse;
import com.example.moviedashboard.dto.response.PageResponse;
import com.example.moviedashboard.service.MovieService;
import com.example.moviedashboard.util.ApiConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.MOVIES)
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @PostMapping
    public ResponseEntity<MovieResponse> create(@Valid @RequestBody CreateMovieRequest request) {
        MovieResponse created = movieService.create(request);
        return ResponseEntity.created(URI.create(ApiConstants.MOVIES + "/" + created.getId()))
                .body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(movieService.getById(id));
    }

    @GetMapping
    public ResponseEntity<PageResponse<MovieResponse>> getAll(
            @RequestParam(defaultValue = ApiConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = ApiConstants.DEFAULT_SIZE) int size,
            @RequestParam(defaultValue = ApiConstants.DEFAULT_SORT_BY) String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = direction.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(PageResponse.from(movieService.getAll(pageable)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MovieResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateMovieRequest request) {
        return ResponseEntity.ok(movieService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        movieService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping("/top-rated")
    public ResponseEntity<PageResponse<MovieResponse>> topRated(
            @RequestParam(defaultValue = "8") int minRating,
            @RequestParam(defaultValue = ApiConstants.DEFAULT_PAGE) int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(PageResponse.from(movieService.getTopRated(minRating, pageable)));
    }

    @GetMapping("/released-after/{year}")
    public ResponseEntity<List<MovieResponse>> releasedAfter(@PathVariable int year) {
        return ResponseEntity.ok(movieService.getReleasedAfter(year));
    }
}
