package com.shivani.movieplex.screen.service;

import com.shivani.movieplex.cinema.repository.CinemaRepository;
import com.shivani.movieplex.cinema.schema.Cinema;
import com.shivani.movieplex.screen.dto.ScreenRequestDto;
import com.shivani.movieplex.screen.dto.ScreenResponseDto;
import com.shivani.movieplex.screen.repository.ScreenRepository;
import com.shivani.movieplex.screen.schema.Screen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final CinemaRepository cinemaRepository;

    // helper
    public Screen findById(Long id){
        return screenRepository.findById(id).orElseThrow(()->new RuntimeException("Screen not found with id: "+id));

    }

    // add screen
    public ScreenResponseDto addScreen(ScreenRequestDto requestDto){
        Cinema cinema = cinemaRepository.findById(requestDto.getCinemaId()).orElseThrow(()-> new RuntimeException("cinema not found with id: "+requestDto.getCinemaId()));

        Screen screen = new Screen();

        screen.setName(requestDto.getName());
        screen.setScreenNumber(requestDto.getScreenNumber());
        screen.setScreenType(requestDto.getScreenType());
        screen.setCapacity(requestDto.getCapacity());
        screen.setCinema(cinema);
        screen.setActive(
                requestDto.getActive() != null
                        ? requestDto.getActive()
                        : true
        );

        Screen savedScreen = screenRepository.save(screen);

        return mapToResponse(savedScreen);
    }

    // map to response
    private ScreenResponseDto mapToResponse(Screen screen) {

        ScreenResponseDto response  = new ScreenResponseDto();

        response.setName(screen.getName());
        response.setScreenNumber(screen.getScreenNumber());
        response.setScreenType(screen.getScreenType());
        response.setCapacity(screen.getCapacity());
        response.setId(screen.getId());
        response.setCinemaName(screen.getCinema().getName());
        response.setCity(screen.getCinema().getCity());
        response.setActive(screen.getActive());

        return response;

    }

    //get all screens
    public List<ScreenResponseDto> getAllScreen(){
        List<Screen> screen = screenRepository.findByDeletedAtIsNull();
        return screen.stream().map(this:: mapToResponse).toList();
    }

    //get screen by id
    public ScreenResponseDto getScreenById(Long id){
        Screen screen = findById(id);
        return mapToResponse(screen);
    }

    //get screen by cinema
    public List<ScreenResponseDto> getScreenByCinemaByCity(String cinemaName, String cityName){
        List<Screen> screens = screenRepository.findByCinemaNameAndCinemaCityAndDeletedAtIsNull(cinemaName,cityName);
        return screens.stream().map(this::mapToResponse).toList();
    }

    //update screen
    public ScreenResponseDto updateScreen(Long id, ScreenRequestDto requestDto){
        Cinema cinema = cinemaRepository.findById(requestDto.getCinemaId()).orElseThrow(()-> new RuntimeException("cinema not found with id: "+requestDto.getCinemaId()));
        Screen screen = findById(id);

        screen.setName(requestDto.getName());
        screen.setScreenType(requestDto.getScreenType());
        screen.setScreenNumber(requestDto.getScreenNumber());
        screen.setCinema(cinema);
        screen.setCapacity(requestDto.getCapacity());
        screen.setActive(requestDto.getActive());

        Screen updatedScreen = screenRepository.save(screen);

        return mapToResponse(updatedScreen);
    }

    // delete screen
    public void deleteScreen(Long id){
        Screen screen = findById(id);
        screen.setDeletedAt(LocalDateTime.now());
        screen.setActive(false);
        screenRepository.save(screen);
    }

    public List<ScreenResponseDto> addScreenInBulk(List<ScreenRequestDto> requestDtoList) {
       return requestDtoList.stream().map(this::addScreen).toList();
    }
}
