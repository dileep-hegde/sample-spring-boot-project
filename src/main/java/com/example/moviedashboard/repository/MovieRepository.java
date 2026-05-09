package com.example.moviedashboard.repository;

import com.example.moviedashboard.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    // Derived query
    Page<Movie> findByLanguageIgnoreCase(String language, Pageable pageable);

    boolean existsByTitleIgnoreCase(String title);

    // JPQL: find movies with rating >= minRating (used for top-rated listing)
    @Query("""
            SELECT m FROM Movie m
            WHERE m.rating >= :minRating
            ORDER BY m.rating DESC
            """)
    Page<Movie> findByMinimumRating(@Param("minRating") int minRating, Pageable pageable);

    // Native: find movies released after a specific year
    @Query(value = "SELECT * FROM movies WHERE release_year > :year ORDER BY release_year DESC",
            nativeQuery = true)
    List<Movie> findReleasedAfter(@Param("year") int year);
}
