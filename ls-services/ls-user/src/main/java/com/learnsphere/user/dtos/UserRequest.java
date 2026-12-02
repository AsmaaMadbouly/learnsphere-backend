package com.learnsphere.user.dtos;

import com.learnsphere.user.entities.UserRole;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserRequest {
    private String email;
    private String firstName;
    private String lastName;
    private UserRole role;
}