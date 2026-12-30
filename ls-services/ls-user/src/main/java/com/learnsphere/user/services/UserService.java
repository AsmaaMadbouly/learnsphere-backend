package com.learnsphere.user.services;

import com.learnsphere.user.dtos.UserRequest;
import com.learnsphere.user.dtos.UserResponse;
import com.learnsphere.user.entities.Users;
import com.learnsphere.user.mappers.UserMapper;
import com.learnsphere.user.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserResponse createUser(UserRequest userRequest) {
        Users user = userMapper.mapUserRequestToUsers(userRequest);
        user = userRepository.save(user);
        return buildUserResponse(user);
    }


    public UserResponse updateUser(Long userId, UserRequest userRequest) {
        Users existingUser = getUser(userId);

        existingUser.setEmail(userRequest.getEmail());
        existingUser.setFirstName(userRequest.getFirstName());
        existingUser.setLastName(userRequest.getLastName());
        existingUser.setRole(userRequest.getRole());
        existingUser.setUpdatedAt(Instant.now());

        Users updatedUser = userRepository.save(existingUser);
        return buildUserResponse(updatedUser);
    }

    public void deleteUser(Long userId) {
        Users existingUser = getUser(userId);
        userRepository.delete(existingUser);
        log.info("Deleted user with ID {}", userId);
    }

    public UserResponse getUserById(Long userId) {
        Users user = getUser(userId);
        return buildUserResponse(user);
    }

    public List<UserResponse> getAllUsers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        List<Users> users = userRepository.findAll(pageable).getContent();
        return users.stream()
                .map(UserService::buildUserResponse)
                .collect(Collectors.toList());
    }

    private Users getUser(Long userId) {
        Users user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return user;
    }

    private static UserResponse buildUserResponse(Users user) {
        return UserResponse
                .builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }

}