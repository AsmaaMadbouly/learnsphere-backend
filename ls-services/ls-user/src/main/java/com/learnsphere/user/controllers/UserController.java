package com.learnsphere.user.controllers;

import com.learnsphere.user.dtos.UserRequest;
import com.learnsphere.user.dtos.UserResponse;
import com.learnsphere.user.services.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "Create, retrieve, update, and delete LearnSphere users")
public class UserController {
   private final UserService userService;

   @PostMapping
   @Operation(summary = "Create a user")
   public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest userRequest) {
       log.info("Creating user: {}", userRequest);
       return ResponseEntity.ok(userService.createUser(userRequest));
   }

    @PutMapping("/{userId}")
    @Operation(summary = "Update a user")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long userId, @RequestBody UserRequest userRequest) {
       log.info("Updating user with ID {}: {}", userId, userRequest);
        return ResponseEntity.ok(userService.updateUser(userId, userRequest));
    }

    @DeleteMapping("/{userId}")
    @Operation(summary = "Delete a user")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        log.info("Deleting user with ID {}", userId);
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get a user by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
       log.info("Fetching user with ID {}", userId);
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping
    @Operation(summary = "Get users with pagination")
    public ResponseEntity<List<UserResponse>> getAllUsers(@RequestParam (defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size) {
        log.info("Fetching all users");
        return ResponseEntity.ok(userService.getAllUsers(page, size));
    }

}