package com.pbo.tugasbesar.services;

import com.pbo.tugasbesar.dtos.user.CreateUserDto;
import com.pbo.tugasbesar.dtos.user.UpdateUserDto;
import com.pbo.tugasbesar.dtos.user.UserDto;
import com.pbo.tugasbesar.entities.User;
import com.pbo.tugasbesar.enums.UserRole;
import com.pbo.tugasbesar.mappers.UserMapper;
import com.pbo.tugasbesar.repositories.UserRepository;
import com.pbo.tugasbesar.repositories.specifications.UserSpecification;
import com.pbo.tugasbesar.security.PasswordHasher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.UUID;

@Service
@Validated
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    @Autowired
    public UserServiceImpl(UserMapper userMapper, UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userMapper = userMapper;
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public UserDto createUser(CreateUserDto dto) {
        User user = userMapper.createUserDtoToUser(dto);
        user.setPassword(passwordHasher.hash(user.getPassword()));

        User savedUser = userRepository.save(user);
        return this.userMapper.userToUserDto(savedUser);
    }

    @Override
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll(UserSpecification.isNotDeleted());
        return userMapper.usersToUserDtos(users);
    }

    @Override
    public UserDto updateUserById(String userId, UpdateUserDto dto) {
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        // Update fields
        if (dto.getUsername() != null) {
            existingUser.setUsername(dto.getUsername());
        }

        if (dto.getPassword() != null) {
            existingUser.setPassword(passwordHasher.hash(dto.getPassword()));
        }

        if (dto.getRole() != null) {
            existingUser.setRole(UserRole.valueOf(dto.getRole()));
        }

        User updatedUser = userRepository.save(existingUser);
        return userMapper.userToUserDto(updatedUser);
    }

    @Override
    public void deleteUser(String userId) {
        long count = userRepository.count(UserSpecification.isNotDeleted());

        if (count <= 1) {
            throw new IllegalStateException("Cannot delete the last user in the system.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));
        userRepository.delete(user);
    }
}
