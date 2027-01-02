package com.shivani.movieplex.cinema.repository;

import com.shivani.movieplex.cinema.dto.CinemaResponseDto;
import com.shivani.movieplex.cinema.schema.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CinemaRepository extends JpaRepository< Cinema,Long> {

    List<Cinema> findByCity(String city);

    @Query("""
    SELECT DISTINCT c.city
    FROM Cinema c
    WHERE c.active = true
      AND c.deletedAt IS NULL
    ORDER BY c.city
""")
    List<String> findAllActiveCities();
}
