package com.sharp.modules.auth;

import com.sharp.modules.auth.dto.AuthResponse;
import com.sharp.modules.auth.dto.ForgotPasswordRequest;
import com.sharp.modules.auth.dto.LoginRequest;
import com.sharp.modules.auth.dto.RefreshRequest;
import com.sharp.modules.auth.dto.RegisterRequest;
import com.sharp.modules.auth.dto.ResetPasswordRequest;
import com.sharp.modules.auth.dto.UserSummary;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    AuthResponse refresh(RefreshRequest request);

    /** Returns a reset token reference. In dev the token is surfaced for testing. */
    String forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);

    UserSummary currentUser();
}
