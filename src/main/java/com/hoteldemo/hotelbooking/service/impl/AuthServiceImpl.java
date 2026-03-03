package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.request.LoginRequest;
import com.hoteldemo.hotelbooking.dto.request.RegisterRequest;
import com.hoteldemo.hotelbooking.dto.response.AuthResponse;
import com.hoteldemo.hotelbooking.entity.User;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.enums.Role;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.repository.UserRepository;
import com.hoteldemo.hotelbooking.security.JwtUtils;
import com.hoteldemo.hotelbooking.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public AuthResponse register(RegisterRequest request) {
        // Kiểm tra username đã tồn tại chưa
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // Kiểm tra email đã tồn tại chưa
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(ErrorCode.USER_EMAIL_EXISTS);
        }

        // Tạo user mới
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(Role.USER)
                .active(true)
                .build();

        User savedUser = userRepository.save(user);

        // Tạo JWT token
        String token = jwtUtils.generateToken(savedUser.getUsername(), savedUser.getRole().name());

        return mapToAuthResponse(savedUser, token);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        // Tìm user theo username
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USER_INVALID_PASSWORD);
        }

        // Kiểm tra tài khoản có active không
        if (!user.getActive()) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "Tài khoản đã bị khóa");
        }

        // Tạo JWT token
        String token = jwtUtils.generateToken(user.getUsername(), user.getRole().name());

        return mapToAuthResponse(user, token);
    }

    private AuthResponse mapToAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .build();
    }
}
