package com.sharp.modules.auth;

import com.sharp.common.exception.BusinessRuleException;
import com.sharp.common.exception.DuplicateResourceException;
import com.sharp.common.exception.ResourceNotFoundException;
import com.sharp.common.security.CustomUserDetails;
import com.sharp.common.security.JwtService;
import com.sharp.modules.auth.dto.AuthResponse;
import com.sharp.modules.auth.dto.ForgotPasswordRequest;
import com.sharp.modules.auth.dto.LoginRequest;
import com.sharp.modules.auth.dto.RefreshRequest;
import com.sharp.modules.auth.dto.RegisterRequest;
import com.sharp.modules.auth.dto.ResetPasswordRequest;
import com.sharp.modules.auth.dto.UserSummary;
import com.sharp.modules.user.Role;
import com.sharp.modules.user.RoleName;
import com.sharp.modules.user.RoleRepository;
import com.sharp.modules.user.User;
import com.sharp.modules.user.UserRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    /**
     * Demo password-reset token store. Production would persist tokens and email
     * them; this in-memory map keeps Slice 1 self-contained and stateless-enough.
     */
    private final Map<String, ResetEntry> resetTokens = new ConcurrentHashMap<>();

    private record ResetEntry(String username, Instant expiresAt) {}

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("User", "username", request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("User", "email", request.email());
        }

        RoleName roleName = request.role() != null ? request.role() : RoleName.PATIENT;
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .phone(request.phone())
                .enabled(true)
                .build();
        user.addRole(role);
        userRepository.save(user);

        log.info("Registered new user '{}' with role {}", user.getUsername(), roleName);
        return issueTokens(new CustomUserDetails(user));
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.usernameOrEmail(), request.password()));
        return issueTokens((CustomUserDetails) authentication.getPrincipal());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest request) {
        String token = request.refreshToken();
        if (!jwtService.isValid(token) || !jwtService.isRefreshToken(token)) {
            throw new BusinessRuleException("Invalid or expired refresh token");
        }
        String username = jwtService.extractUsername(token);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return issueTokens(new CustomUserDetails(user));
    }

    @Override
    @Transactional(readOnly = true)
    public String forgotPassword(ForgotPasswordRequest request) {
        return userRepository.findByEmail(request.email())
                .map(user -> {
                    String token = UUID.randomUUID().toString();
                    resetTokens.put(token,
                            new ResetEntry(user.getUsername(), Instant.now().plus(30, ChronoUnit.MINUTES)));
                    log.info("Password reset token for '{}': {}", user.getUsername(), token);
                    return token;
                })
                .orElse(null); // caller returns a generic message regardless (no user enumeration)
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        ResetEntry entry = resetTokens.get(request.token());
        if (entry == null || entry.expiresAt().isBefore(Instant.now())) {
            resetTokens.remove(request.token());
            throw new BusinessRuleException("Invalid or expired reset token");
        }
        User user = userRepository.findByUsername(entry.username())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", entry.username()));
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        resetTokens.remove(request.token());
        log.info("Password reset for '{}'", user.getUsername());
    }

    @Override
    public UserSummary currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails principal)) {
            throw new BusinessRuleException("No authenticated user");
        }
        return UserSummary.from(principal);
    }

    private AuthResponse issueTokens(CustomUserDetails principal) {
        String access = jwtService.generateAccessToken(principal);
        String refresh = jwtService.generateRefreshToken(principal);
        return AuthResponse.of(access, refresh, jwtService.getAccessTokenSeconds(),
                UserSummary.from(principal));
    }
}
