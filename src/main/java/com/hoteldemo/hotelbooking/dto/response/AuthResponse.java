package com.hoteldemo.hotelbooking.dto.response;

import com.hoteldemo.hotelbooking.enums.Role;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private Long id;
    private String username;
    private String fullName;
    private String email;
    private Role role;
    private String token;
}
