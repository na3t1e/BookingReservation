package com.example.bookreservation.mapper;

import com.example.bookreservation.dto.UserDto;
import com.example.bookreservation.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(UserDto dto);
}
