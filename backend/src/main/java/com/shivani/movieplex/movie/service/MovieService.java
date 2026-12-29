package com.shivani.movieplex.movie.service;

import com.shivani.movieplex.movie.dto.MovieRequestDto;
import com.shivani.movieplex.movie.dto.MovieResponseDto;
import com.shivani.movieplex.movie.repository.MovieRepository;
import com.shivani.movieplex.movie.schema.Movie;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;
    private final S3Service s3Service;


//    Helper method
    private Movie findMovieById(Long id){
       return movieRepository.findById(id).orElseThrow(()->  new RuntimeException("Movie not found with id:"+id));

    }

    // 1. get all movies
    public List<MovieResponseDto> getAllMovies(){
        List<Movie> movies = movieRepository.findAll();

        return movies.stream().map(this::mapToResponse).toList();

    }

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

    // 2. get movie by id
    public MovieResponseDto getMovieById(Long id){
       Movie movie = findMovieById(id);
       return mapToResponse(movie);


    }

    // 3. get movie by exact title
    public MovieResponseDto getMovieByTitle(String title){
        Movie movie  =  movieRepository.findByTitleIgnoreCase(title).orElseThrow(()-> new RuntimeException("Movie not found:"+title));
        return mapToResponse(movie);
    }

//    // Search movies by title or description
//    public List<Movie> searchMovies(String Keyword){
//        return movieRepository.findByTitleContainingIgnoreCaseorDescriptionContainingIgnoreCase(keyword,keyword);
//    }

    //4.Filter by genre
    public List<MovieResponseDto> getMoviesByGenre(String genre){
        List<Movie> movies =  movieRepository.findByGenreIgnoreCase(genre);
        return movies.stream().map(this::mapToResponse).toList();
    }

    //5.Filter by language
    public List<MovieResponseDto> getMoviesBylanguage(String genre){
        List<Movie> movies =  movieRepository.findByLanguageIgnoreCase(genre);
        return movies.stream().map(this::mapToResponse).toList();
    }

    //6.Filter by certification
    public List<MovieResponseDto> getMoviesByCertification(String genre){
        List<Movie> movies =  movieRepository.findByCertificationIgnoreCase(genre);
        return movies.stream().map(this::mapToResponse).toList();
    }

    //7.get upcoming movies
    public List<MovieResponseDto> getUpcomingMovies(){
        List<Movie> movies = movieRepository.findByReleaseDateAfter(LocalDate.now());
        return movies.stream().map(this::mapToResponse).toList();
    }

    //8. get released movies
    public List<MovieResponseDto> getReleasedMovies(){
        List<Movie> movies =movieRepository.findByReleaseDateLessThanEqual(LocalDate.now());
        return movies.stream().map(this::mapToResponse).toList();
    }

    //9.get movies with minimum rating
    public List<MovieResponseDto> getMoviesByMinimumRating(Double rating){
        List<Movie> movies =movieRepository.findByRatingGreaterThanEqual(rating);
        return movies.stream().map(this::mapToResponse).toList();
    }

    // 10.Filter by genre and language
    public List<MovieResponseDto> getMoviesByGenreAndLanguage(
            String genre,
            String language
    ) {
        List<Movie> movies =  movieRepository.findByGenreIgnoreCaseAndLanguageIgnoreCase(genre, language);
        return movies.stream().map(this::mapToResponse).toList();
    }

    // 11.Add a movie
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

//        This makes it clear that you're mapping the entity after the database save.
        Movie savedMovie = movieRepository.save(movie);

        return mapToResponse(savedMovie);

    }

    // add movies in bulk
    public List<MovieResponseDto> addMovieInBulk(List<MovieRequestDto> requestDtoList){
        return requestDtoList.stream().map(this::addMovie).toList();
    }

    // 12.Update a movie
    public MovieResponseDto updateMovie(Long id, MovieRequestDto requestDto) {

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

    //13. Delete a movie   // we should always do soft delete
    public void deleteMovie(Long id) {
        Movie movie = findMovieById(id);
        movie.setDeletedAt(LocalDateTime.now());

        // This tells Spring Data JPA to persist the entity's changes to the database.
        movieRepository.save(movie);   //Because changing a Java object doesn't automatically mean the change is saved in the database in every situation.
    }

    // get all trending movies
    public List<MovieResponseDto> getTrendingMovies(){
        List<Movie> movies =  movieRepository.findAllByTrendingTrue();
        return movies.stream().map(this:: mapToResponse).toList();
    }

}
