package com.shivani.movieplex.auth.dto;

import com.shivani.movieplex.auth.schema.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponseDto {

    private Long userId;
    private String name;
    private String email;
    private Role role;
}