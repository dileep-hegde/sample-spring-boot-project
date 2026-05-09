package com.example.moviedashboard.controller;

import com.example.moviedashboard.dto.request.CreateGenreRequest;
import com.example.moviedashboard.dto.response.GenreResponse;
import com.example.moviedashboard.service.GenreService;
import com.example.moviedashboard.util.ApiConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(ApiConstants.GENRES)
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @PostMapping
    public ResponseEntity<GenreResponse> create(@Valid @RequestBody CreateGenreRequest request) {
        GenreResponse created = genreService.create(request);
        return ResponseEntity.created(URI.create(ApiConstants.GENRES + "/" + created.getId()))
                .body(created);
    }

    @GetMapping
    public ResponseEntity<List<GenreResponse>> getAll() {
        return ResponseEntity.ok(genreService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GenreResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(genreService.getById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        genreService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
