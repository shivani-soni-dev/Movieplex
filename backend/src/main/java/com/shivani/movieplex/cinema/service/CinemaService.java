package com.shivani.movieplex.cinema.service;

import com.shivani.movieplex.cinema.dto.CinemaRequestDto;
import com.shivani.movieplex.cinema.dto.CinemaResponseDto;
import com.shivani.movieplex.cinema.repository.CinemaRepository;
import com.shivani.movieplex.cinema.schema.Cinema;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CinemaService {

    private final CinemaRepository cinemaRepository;

    //helper
    private Cinema findById(Long id){
        return cinemaRepository.findById(id).orElseThrow(() -> new RuntimeException("cinema not found with id: "+id));
    }

    // add cinema
    public CinemaResponseDto addCinema(CinemaRequestDto requestDto){
        Cinema cinema = new Cinema();

        cinema.setName(requestDto.getName());
        cinema.setAddress(requestDto.getAddress());
        cinema.setCity(requestDto.getCity());
        cinema.setState(requestDto.getState());
        cinema.setActive(requestDto.getActive());

        Cinema savedCinema = cinemaRepository.save(cinema);

        return mapToResponse(savedCinema);


    }

    // map cinema to response
    private CinemaResponseDto mapToResponse(Cinema savedCinema) {

        CinemaResponseDto response = new CinemaResponseDto();

        response.setName(savedCinema.getName());
        response.setAddress(savedCinema.getAddress());
        response.setCity(savedCinema.getCity());
        response.setState(savedCinema.getState());
        response.setActive(savedCinema.getActive());

        return response;
    }

    // add cinema in bulk
    public List<CinemaResponseDto> addCinemaInBulk(List<CinemaRequestDto> requestDtoList){
        return requestDtoList.stream().map(this::addCinema).toList();
    }

    //get all cinema
    public List<CinemaResponseDto> getAllCinemas(){
        List<Cinema> cinema = cinemaRepository.findAll();
        return cinema.stream().map(this::mapToResponse).toList();

    }

    // get cinema with id
    public CinemaResponseDto getCinemaById(Long id){
        Cinema cinema = cinemaRepository.findById(id).orElseThrow(() -> new RuntimeException("cinema not found with id: "+id));
        return mapToResponse(cinema);
    }

    // get cinema by city
    public List<CinemaResponseDto> getCinemaByCity(String city){
        List<Cinema> cinemas = cinemaRepository.findByCity(city);
        return cinemas.stream().map(this::mapToResponse).toList();
    }

    // update cinema
    public CinemaResponseDto updateCinema(Long id,CinemaRequestDto requestDto){

        Cinema cinema = findById(id);

        cinema.setName(requestDto.getName());
        cinema.setAddress(requestDto.getAddress());
        cinema.setCity(requestDto.getCity());
        cinema.setState(requestDto.getState());
        cinema.setActive(requestDto.getActive());

        Cinema updatedCinema = cinemaRepository.save(cinema);

        return mapToResponse(updatedCinema);
    }

    //delete cinema
    public void deleteCinema(Long id){
        Cinema cinema = findById(id);
        cinema.setDeletedAt(LocalDateTime.now());
        cinemaRepository.save(cinema);
    }


    public List<String> getAllCities() {
        return cinemaRepository.findAllActiveCities();
    }
}
