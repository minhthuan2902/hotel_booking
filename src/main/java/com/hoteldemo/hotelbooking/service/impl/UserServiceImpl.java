package com.hoteldemo.hotelbooking.service.impl;

import com.hoteldemo.hotelbooking.dto.request.ChangePasswordRequest;
import com.hoteldemo.hotelbooking.dto.request.UpdateProfileRequest;
import com.hoteldemo.hotelbooking.dto.response.UserProfileResponse;
import com.hoteldemo.hotelbooking.entity.User;
import com.hoteldemo.hotelbooking.enums.ErrorCode;
import com.hoteldemo.hotelbooking.exception.BusinessException;
import com.hoteldemo.hotelbooking.repository.UserRepository;
import com.hoteldemo.hotelbooking.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {
        User currentUser = getCurrentUser();
        return mapToProfileResponse(currentUser);
    }

    @Override
    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        User currentUser = getCurrentUser();

        // Cập nhật fullName nếu có
        if (StringUtils.hasText(request.getFullName())) {
            currentUser.setFullName(request.getFullName());
        }

        // Cập nhật email nếu có và khác email hiện tại
        if (StringUtils.hasText(request.getEmail()) 
                && !request.getEmail().equals(currentUser.getEmail())) {
            // Kiểm tra email đã tồn tại chưa
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new BusinessException(ErrorCode.USER_EMAIL_EXISTS);
            }
            currentUser.setEmail(request.getEmail());
        }

        // Cập nhật số điện thoại nếu có
        if (request.getPhone() != null) {
            currentUser.setPhone(request.getPhone());
        }

        User savedUser = userRepository.save(currentUser);
        return mapToProfileResponse(savedUser);
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        User currentUser = getCurrentUser();

        // Kiểm tra mật khẩu hiện tại
        if (!passwordEncoder.matches(request.getCurrentPassword(), currentUser.getPassword())) {
            throw new BusinessException(ErrorCode.USER_INVALID_PASSWORD, "Mật khẩu hiện tại không đúng");
        }

        // Kiểm tra mật khẩu mới và xác nhận mật khẩu
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "Mật khẩu mới và xác nhận mật khẩu không khớp");
        }

        // Cập nhật mật khẩu mới
        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
    }

    /**
     * Lấy user hiện tại từ SecurityContext
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }

        Object principal = authentication.getPrincipal();
        
        if (principal instanceof User) {
            return (User) principal;
        }
        
        throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }

    /**
     * Map User entity sang UserProfileResponse DTO
     */
    private UserProfileResponse mapToProfileResponse(User user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
