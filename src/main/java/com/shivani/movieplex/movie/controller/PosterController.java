package com.shivani.movieplex.movie.controller;

import com.shivani.movieplex.movie.service.S3Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
public class PosterController {

    private final S3Service s3Service;

    public PosterController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @GetMapping("/api/poster-url")
    public String getPosterUrl(@RequestParam String fileName) {
        return s3Service.getPosterUrl(fileName);
    }
}
