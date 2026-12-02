package com.bookapi.main.mapper;

import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.entity.User;
import org.mapstruct.Mapper;

/** Converts reader account entities into safe API response DTOs. */
@Mapper(componentModel = "spring")
public interface UserMapper {

    /** Maps public profile fields while leaving credential data out. */
    UserResponseDto toResponseDto(User user);
}
