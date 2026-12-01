package com.shivani.movieplex.movie.repository;

import com.shivani.movieplex.movie.schema.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MovieRepository extends JpaRepository<Movie,Long> {

    Optional<Movie> findByTitleIgnoreCase(String title);

    List<Movie> findByCertificationIgnoreCase(String genre);

    List<Movie> findByLanguageIgnoreCase(String genre);

    List<Movie> findByGenreIgnoreCase(String genre);

    List<Movie> findByReleaseDateAfter(LocalDate now);

    List<Movie> findByReleaseDateLessThanEqual(LocalDate now);

    List<Movie> findByRatingGreaterThanEqual(Double rating);

    List<Movie> findByGenreIgnoreCaseAndLanguageIgnoreCase(String genre, String language);

    List<Movie> findAllByTrendingTrue();

//    List<Movie> findByTitleContainingIgnoreCaseorDescriptionContainingIgnoreCase(String keyword, keyword);
}
