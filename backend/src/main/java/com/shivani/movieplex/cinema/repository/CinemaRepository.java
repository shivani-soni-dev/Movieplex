package com.shivani.movieplex.cinema.repository;

import com.shivani.movieplex.cinema.dto.CinemaResponseDto;
import com.shivani.movieplex.cinema.schema.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CinemaRepository extends JpaRepository< Cinema,Long> {

    List<Cinema> findByCity(String city);
}
