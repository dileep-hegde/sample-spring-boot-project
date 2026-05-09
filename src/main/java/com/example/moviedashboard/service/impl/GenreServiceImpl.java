package com.example.moviedashboard.service.impl;

import com.example.moviedashboard.dto.request.CreateGenreRequest;
import com.example.moviedashboard.dto.response.GenreResponse;
import com.example.moviedashboard.entity.Genre;
import com.example.moviedashboard.exception.BadRequestException;
import com.example.moviedashboard.exception.ResourceNotFoundException;
import com.example.moviedashboard.mapper.GenreMapper;
import com.example.moviedashboard.repository.GenreRepository;
import com.example.moviedashboard.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;

    @Override
    public GenreResponse create(CreateGenreRequest request) {
        if (genreRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BadRequestException("Genre '" + request.getName() + "' already exists");
        }
        Genre saved = genreRepository.save(Genre.builder().name(request.getName()).build());
        return genreMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public GenreResponse getById(Long id) {
        return genreRepository.findById(id)
                .map(genreMapper::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.of("Genre", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GenreResponse> getAll() {
        return genreRepository.findAll().stream().map(genreMapper::toResponse).toList();
    }

    @Override
    public void delete(Long id) {
        if (!genreRepository.existsById(id)) {
            throw ResourceNotFoundException.of("Genre", id);
        }
        genreRepository.deleteById(id);
    }
}
