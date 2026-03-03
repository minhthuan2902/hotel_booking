package com.hoteldemo.hotelbooking.service;

import com.hoteldemo.hotelbooking.dto.request.ChangePasswordRequest;
import com.hoteldemo.hotelbooking.dto.request.UpdateProfileRequest;
import com.hoteldemo.hotelbooking.dto.response.UserProfileResponse;

public interface UserService {

    /**
     * Lấy thông tin profile của user hiện tại
     */
    UserProfileResponse getCurrentUserProfile();

    /**
     * Cập nhật thông tin profile của user hiện tại
     */
    UserProfileResponse updateProfile(UpdateProfileRequest request);

    /**
     * Đổi mật khẩu của user hiện tại
     */
    void changePassword(ChangePasswordRequest request);
}
