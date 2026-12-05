package com.shivani.movieplex.movie.service;

import com.shivani.movieplex.movie.repository.MovieRepository;
import com.shivani.movieplex.movie.schema.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PosterMatchingService {

    private final S3Service s3Service;
    private final MovieRepository movieRepository;

    private String normalize(String value) {
        return value.toLowerCase()
                .replaceAll("\\.(jpg|jpeg|png|webp)$", "")
                .replaceAll("[^a-z0-9]", "")
                .replaceFirst("^the", "");
    }

    @Transactional
    public void matchExistingMovies() {

        List<String> keys = s3Service.getAllPosterKeys();
        List<Movie> movies = movieRepository.findAll();

        for (Movie movie : movies) {

            String title = normalize(movie.getTitle());

            List<String> matches = keys.stream()
                    .filter(key -> {
                        String fileName = key.substring(key.lastIndexOf("/") + 1);
                        return normalize(fileName).equals(title);
                    })
                    .toList();

            if (matches.size() == 1) {
                movie.setPosterKey(matches.get(0));
                System.out.println("Matched: " + movie.getTitle());
            } else {
                System.out.println("No unique match: " + movie.getTitle());
            }
        }

        movieRepository.saveAll(movies);
    }
}