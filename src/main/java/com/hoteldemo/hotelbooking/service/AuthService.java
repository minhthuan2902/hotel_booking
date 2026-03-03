package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.request.LoginRequest;
import com.hoteldemo.hotelbooking.dto.request.RegisterRequest;
import com.hoteldemo.hotelbooking.dto.response.AuthResponse;

public interface AuthService {
    
    AuthResponse register(RegisterRequest request);
    
    AuthResponse login(LoginRequest request);
}
