package com.shivani.movieplex.movie.service;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PosterMigrationRunner implements CommandLineRunner {

    private final PosterMatchingService posterMatchingService;

    @Override
    public void run(String... args) {
        posterMatchingService.matchExistingMovies();
    }
}