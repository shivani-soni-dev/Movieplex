package com.shivani.movieplex.controller;

import com.shivani.movieplex.dto.MovieRequestDto;
import com.shivani.movieplex.dto.MovieResponseDto;
import com.shivani.movieplex.schema.Movie;
import com.shivani.movieplex.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/movie")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class MovieController{

    private final MovieService movieService;

    //find movieById
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponseDto> getMovieById(@PathVariable Long id){
        MovieResponseDto movie = movieService.getMovieById(id);
        return ResponseEntity.ok(movie);
    }

    //findAllMovie
    @GetMapping()
    public ResponseEntity<List<MovieResponseDto>> getAllMovies(){
        List<MovieResponseDto> movies = movieService.getAllMovies();
        return ResponseEntity.ok(movies);
    }

    // 3. get movie by exact title
    @GetMapping("/title/{title}")
    public ResponseEntity<MovieResponseDto> getMovieByTitle(@PathVariable String title){
        MovieResponseDto movie = movieService.getMovieByTitle(title);
        return ResponseEntity.ok(movie);
    }

    //5.Filter by language
    @GetMapping("/language/{language}")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByLanguage(@PathVariable String language){
        List<MovieResponseDto> movie = movieService.getMoviesBylanguage(language);
        return ResponseEntity.ok(movie);
    }

    //6.Filter by certification
    @GetMapping("/certification/{certification}")
    public ResponseEntity<List<MovieResponseDto>> getMovieByCertification(@PathVariable String certification){
        List<MovieResponseDto> movies = movieService.getMoviesByCertification(certification);
        return ResponseEntity.ok(movies);
    }
    //6.Filter by genre
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<MovieResponseDto>> getMovieByGenre(@PathVariable String genre){
        List<MovieResponseDto> movies = movieService.getMoviesByGenre(genre);
        return ResponseEntity.ok(movies);
    }

    //7.get upcoming movies
    @GetMapping("/upcoming-movies")
    public ResponseEntity<List<MovieResponseDto>> getUpcomingMovies(){
        List<MovieResponseDto> movies = movieService.getUpcomingMovies();
        return ResponseEntity.ok(movies);
    }
    //8. get released movies
    @GetMapping("/released-movies")
    public ResponseEntity<List<MovieResponseDto>> getReleasedMovies(){
        List<MovieResponseDto> movies = movieService.getReleasedMovies();
        return ResponseEntity.ok(movies);
    }

    //9.get movies with minimum rating
    @GetMapping("/rating/{rating}")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByMinimumRating(@PathVariable Double rating){
        List<MovieResponseDto> movies = movieService.getMoviesByMinimumRating(rating);
        return ResponseEntity.ok(movies);
    }

    // 10.Filter by genre and language
    @GetMapping("/genre/{genre}/language/{language}")
    public ResponseEntity<List<MovieResponseDto>> getMoviesByGenreAndLanguage(@PathVariable String genre, @PathVariable String language){
        List<MovieResponseDto> movies = movieService.getMoviesByGenreAndLanguage(genre, language);
        return ResponseEntity.ok(movies);
    }

    // 11.Add a movie
    @PostMapping()
    public ResponseEntity<MovieResponseDto> addMovie(@RequestBody MovieRequestDto requestDto){
        MovieResponseDto movie = movieService.addMovie(requestDto);
        return ResponseEntity.ok(movie);
    }

    @PostMapping("/Bulk")
    public ResponseEntity<List<MovieResponseDto>> addMovieInBulk(@RequestBody List<MovieRequestDto> requestDtoList){
        List<MovieResponseDto> movies = movieService.addMovieInBulk(requestDtoList);
        return ResponseEntity.ok(movies);
    }
    // 12.Update a movie
    @PutMapping("/update-movie/{id}")
    public ResponseEntity<MovieResponseDto> updateMovie(@PathVariable Long id, @RequestBody MovieRequestDto requestDto){
        MovieResponseDto movie = movieService.updateMovie(id,requestDto);
        return ResponseEntity.ok(movie);
    }

    //13. Delete a movie   // we should always do soft delete
    @DeleteMapping("/delete-movie/{id}")
    public ResponseEntity<String> deleteMovie(@PathVariable Long id){
        movieService.deleteMovie(id);
        return ResponseEntity.ok("movie deleted successfully");
    }

    //  get all trending movies
    @GetMapping("/trending-movies")
    public ResponseEntity<List<MovieResponseDto>> getTrendingMovies(){
        List<MovieResponseDto> movie = movieService.getTrendingMovies();
        return ResponseEntity.ok(movie);
    }

}
