package com.faunatracker.fauna.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.faunatracker.fauna.dto.UserRequestDTO;
import com.faunatracker.fauna.dto.UserResponseDTO;
import com.faunatracker.fauna.model.User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserResponseDTO toDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User toEntity(UserRequestDTO dto);
}
