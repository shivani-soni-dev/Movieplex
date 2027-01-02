
package com.shivani.movieplex.movie.service;

import com.shivani.movieplex.movie.dto.MovieRequestDto;
import com.shivani.movieplex.movie.dto.MovieResponseDto;
import com.shivani.movieplex.movie.repository.MovieRepository;
import com.shivani.movieplex.movie.schema.Movie;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final S3Service s3Service;

    // Helper method: Find movie by ID
    private Movie findMovieById(Long id) {

        return movieRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Movie not found with id: " + id
                        )
                );
    }

    // Helper method: Convert Movie entity into MovieResponseDto
    private MovieResponseDto mapToResponse(Movie movie) {

        MovieResponseDto response = new MovieResponseDto();

        response.setId(movie.getId());
        response.setTitle(movie.getTitle());
        response.setDescription(movie.getDescription());
        response.setGenre(movie.getGenre());
        response.setLanguage(movie.getLanguage());
        response.setCertification(movie.getCertification());
        response.setRating(movie.getRating());
        response.setDurationMinutes(movie.getDurationMinutes());

        response.setPosterUrl(
                movie.getPosterKey() != null
                        ? s3Service.getPosterUrl(movie.getPosterKey())
                        : null
        );

        response.setReleaseDate(movie.getReleaseDate());
        response.setTrending(movie.getTrending());

        return response;
    }

    // Helper method: Convert movie list into ArrayList of response DTOs
    private List<MovieResponseDto> mapToResponseList(List<Movie> movies) {

        return movies.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    // 1. Get all movies
    @Cacheable(cacheNames = "allMovies")
    public List<MovieResponseDto> getAllMovies() {

        List<Movie> movies = movieRepository.findAll();

        return mapToResponseList(movies);
    }

    // 2. Get movie by ID
    @Cacheable(
            cacheNames = "movieById",
            key = "#p0"
    )
    public MovieResponseDto getMovieById(Long id) {

        Movie movie = findMovieById(id);

        return mapToResponse(movie);
    }

    // 3. Get movie by exact title
    @Cacheable(
            cacheNames = "movieByTitle",
            key = "#p0.trim().toLowerCase()"
    )
    public MovieResponseDto getMovieByTitle(String title) {

        Movie movie = movieRepository
                .findByTitleIgnoreCase(title)
                .orElseThrow(() ->
                        new RuntimeException("Movie not found: " + title)
                );

        return mapToResponse(movie);
    }

    // 4. Filter movies by genre
    @Cacheable(
            cacheNames = "moviesByGenre",
            key = "#p0.trim().toLowerCase()"
    )
    public List<MovieResponseDto> getMoviesByGenre(String genre) {

        List<Movie> movies =
                movieRepository.findByGenreIgnoreCase(genre);

        return mapToResponseList(movies);
    }

    // 5. Filter movies by language
    @Cacheable(
            cacheNames = "moviesByLanguage",
            key = "#p0.trim().toLowerCase()"
    )
    public List<MovieResponseDto> getMoviesBylanguage(String genre) {

        List<Movie> movies =
                movieRepository.findByLanguageIgnoreCase(genre);

        return mapToResponseList(movies);
    }

    // 6. Filter movies by certification
    @Cacheable(
            cacheNames = "moviesByCertification",
            key = "#p0.trim().toLowerCase()"
    )
    public List<MovieResponseDto> getMoviesByCertification(String genre) {

        List<Movie> movies =
                movieRepository.findByCertificationIgnoreCase(genre);

        return mapToResponseList(movies);
    }

    // 7. Get upcoming movies
    @Cacheable(cacheNames = "upcomingMovies")
    public List<MovieResponseDto> getUpcomingMovies() {

        List<Movie> movies =
                movieRepository.findByReleaseDateAfter(LocalDate.now());

        return mapToResponseList(movies);
    }

    // 8. Get released movies
    @Cacheable(cacheNames = "releasedMovies")
    public List<MovieResponseDto> getReleasedMovies() {

        List<Movie> movies =
                movieRepository.findByReleaseDateLessThanEqual(LocalDate.now());

        return mapToResponseList(movies);
    }

    // 9. Get movies with minimum rating
    @Cacheable(
            cacheNames = "moviesByMinimumRating",
            key = "#p0"
    )
    public List<MovieResponseDto> getMoviesByMinimumRating(Double rating) {

        List<Movie> movies =
                movieRepository.findByRatingGreaterThanEqual(rating);

        return mapToResponseList(movies);
    }

    // 10. Filter movies by genre and language
    @Cacheable(
            cacheNames = "moviesByGenreAndLanguage",
            key = "#p0.trim().toLowerCase() + ':' + #p1.trim().toLowerCase()"
    )
    public List<MovieResponseDto> getMoviesByGenreAndLanguage(
            String genre,
            String language
    ) {

        List<Movie> movies =
                movieRepository.findByGenreIgnoreCaseAndLanguageIgnoreCase(
                        genre,
                        language
                );

        return mapToResponseList(movies);
    }

    // Common cache eviction for movie modifications

    // 11. Add a movie
    @CacheEvict(
            cacheNames = {
                    "allMovies",
                    "movieById",
                    "movieByTitle",
                    "moviesByGenre",
                    "moviesByLanguage",
                    "moviesByCertification",
                    "upcomingMovies",
                    "releasedMovies",
                    "moviesByMinimumRating",
                    "moviesByGenreAndLanguage",
                    "trendingMovies"
            },
            allEntries = true
    )
    public MovieResponseDto addMovie(MovieRequestDto movieRequestDto) {

        Movie movie = new Movie();

        movie.setTitle(movieRequestDto.getTitle());
        movie.setDescription(movieRequestDto.getDescription());
        movie.setRating(movieRequestDto.getRating());
        movie.setLanguage(movieRequestDto.getLanguage());
        movie.setGenre(movieRequestDto.getGenre());
        movie.setTrending(movieRequestDto.getTrending());
        movie.setCertification(movieRequestDto.getCertification());
        movie.setReleaseDate(movieRequestDto.getReleaseDate());
        movie.setDurationMinutes(movieRequestDto.getDurationMinutes());

        Movie savedMovie = movieRepository.save(movie);

        return mapToResponse(savedMovie);
    }

    // Add movies in bulk
    @CacheEvict(
            cacheNames = {
                    "allMovies",
                    "movieById",
                    "movieByTitle",
                    "moviesByGenre",
                    "moviesByLanguage",
                    "moviesByCertification",
                    "upcomingMovies",
                    "releasedMovies",
                    "moviesByMinimumRating",
                    "moviesByGenreAndLanguage",
                    "trendingMovies"
            },
            allEntries = true
    )
    public List<MovieResponseDto> addMovieInBulk(
            List<MovieRequestDto> requestDtoList
    ) {

        List<MovieResponseDto> responses = new ArrayList<>();

        for (MovieRequestDto request : requestDtoList) {
            responses.add(addMovie(request));
        }

        return responses;
    }

    // 12. Update a movie
    @CacheEvict(
            cacheNames = {
                    "allMovies",
                    "movieById",
                    "movieByTitle",
                    "moviesByGenre",
                    "moviesByLanguage",
                    "moviesByCertification",
                    "upcomingMovies",
                    "releasedMovies",
                    "moviesByMinimumRating",
                    "moviesByGenreAndLanguage",
                    "trendingMovies"
            },
            allEntries = true
    )
    public MovieResponseDto updateMovie(
            Long id,
            MovieRequestDto requestDto
    ) {

        Movie existingMovie = findMovieById(id);

        existingMovie.setTitle(requestDto.getTitle());
        existingMovie.setDescription(requestDto.getDescription());
        existingMovie.setRating(requestDto.getRating());
        existingMovie.setLanguage(requestDto.getLanguage());
        existingMovie.setGenre(requestDto.getGenre());
        existingMovie.setCertification(requestDto.getCertification());
        existingMovie.setReleaseDate(requestDto.getReleaseDate());
        existingMovie.setDurationMinutes(requestDto.getDurationMinutes());
        existingMovie.setTrending(requestDto.getTrending());

        Movie savedMovie = movieRepository.save(existingMovie);

        return mapToResponse(savedMovie);
    }

    // 13. Delete a movie (Soft Delete)
    @CacheEvict(
            cacheNames = {
                    "allMovies",
                    "movieById",
                    "movieByTitle",
                    "moviesByGenre",
                    "moviesByLanguage",
                    "moviesByCertification",
                    "upcomingMovies",
                    "releasedMovies",
                    "moviesByMinimumRating",
                    "moviesByGenreAndLanguage",
                    "trendingMovies"
            },
            allEntries = true
    )
    public void deleteMovie(Long id) {

        Movie movie = findMovieById(id);

        movie.setDeletedAt(LocalDateTime.now());

        movieRepository.save(movie);
    }

    // 14. Get trending movies
    @Cacheable(cacheNames = "trendingMovies")
    public List<MovieResponseDto> getTrendingMovies() {

        List<Movie> movies =
                movieRepository.findAllByTrendingTrue();

        return mapToResponseList(movies);
    }
}
