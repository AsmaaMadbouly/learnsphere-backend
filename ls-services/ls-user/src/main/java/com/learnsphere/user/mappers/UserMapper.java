package com.learnsphere.user.mappers;

import com.learnsphere.user.dtos.UserRequest;
import com.learnsphere.user.entities.Users;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Slf4j
public class UserMapper {

    public Users mapUserRequestToUsers(UserRequest userRequest) {
        log.info("Mapping UserRequest to Users entity: {}", userRequest);
        Users user = new Users();
        user.setEmail(userRequest.getEmail());
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        // set const word as of now
        user.setPassword("password");
        user.setActive(true);
        user.setRole(userRequest.getRole());
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(user.getCreatedAt());
        return user;
    }
}