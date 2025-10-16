package com.pbo.tugasbesar.mappers;

import com.pbo.tugasbesar.dtos.user.CreateUserDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import com.pbo.tugasbesar.entities.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User createUserDtoToUser(CreateUserDto createUserDto);
    UserDto userToUserDto(User user);
    List<UserDto> usersToUserDtos(List<User> users);
}
