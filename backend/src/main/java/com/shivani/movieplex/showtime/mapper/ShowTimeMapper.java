package com.shivani.movieplex.showtime.mapper;

import com.shivani.movieplex.showtime.dto.ShowTimeRequestDto;
import com.shivani.movieplex.showtime.dto.ShowTimeResponseDto;
import com.shivani.movieplex.showtime.schema.ShowTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(componentModel = "spring")
public interface ShowTimeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "movie", ignore = true)
    @Mapping(target = "screen", ignore = true)
    ShowTime toEntity(ShowTimeRequestDto requestDto);


    @Mapping(target = "movieId", source = "movie.id")
    @Mapping(target = "movieTitle", source = "movie.title")
    @Mapping(target = "screenId", source = "screen.id")
    @Mapping(target = "screenName", source = "screen.name")
    @Mapping(target = "cinemaName", source = "screen.cinema.name")
    @Mapping(target = "cinemaCity", source = "screen.cinema.city")
    ShowTimeResponseDto toResponseDto(ShowTime showTime);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "movie", ignore = true)
    @Mapping(target = "screen", ignore = true)
    void updateEntity(
            ShowTimeRequestDto requestDto,
            @MappingTarget ShowTime showTime
    );
}


