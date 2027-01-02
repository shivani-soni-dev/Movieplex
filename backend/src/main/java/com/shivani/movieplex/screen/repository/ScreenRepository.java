package com.shivani.movieplex.screen.repository;

import com.shivani.movieplex.screen.dto.ScreenResponseDto;
import com.shivani.movieplex.screen.schema.Screen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScreenRepository extends JpaRepository<Screen,Long> {
    List<Screen> findByCinemaNameAndCinemaCityAndDeletedAtIsNull(
            String cinemaName,
            String cityName
    );

    List<Screen> findByDeletedAtIsNull();

    List<Screen> findByActiveTrueAndDeletedAtIsNull();
}
