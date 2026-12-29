package com.shivani.movieplex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MovieplexApplication {

	public static void main(String[] args) {
		SpringApplication.run(MovieplexApplication.class, args);
	}

}
