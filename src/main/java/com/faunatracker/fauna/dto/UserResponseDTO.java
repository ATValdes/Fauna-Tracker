package com.faunatracker.fauna.dto;

import java.util.Set;

import com.faunatracker.fauna.model.Role;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private Set<Role> roles;
}
