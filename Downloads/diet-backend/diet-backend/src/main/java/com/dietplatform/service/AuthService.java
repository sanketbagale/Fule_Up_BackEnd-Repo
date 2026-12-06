package com.dietplatform.service;

import com.dietplatform.dto.Dtos.*;
import com.dietplatform.entity.Role;
import com.dietplatform.entity.User;
import com.dietplatform.exception.ApiException;
import com.dietplatform.repository.UserRepository;
import com.dietplatform.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    @Transactional
    public UserResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User u = new User();
        u.setFullName(r.fullName().trim());
        u.setEmail(email);
        u.setPhone(r.phone() == null || r.phone().isBlank() ? null : r.phone().trim());
        u.setPassword(encoder.encode(r.password()));
        u.setRole(Role.USER);              // public sign-up can never create an admin
        return toResponse(userRepo.save(u));
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest r) {
        User u = userRepo.findByEmail(r.email().trim().toLowerCase())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!u.isActive() || !encoder.matches(r.password(), u.getPassword())) {
            throw ApiException.unauthorized("Invalid email or password");
        }
        return new LoginResponse(jwtService.generate(u), toResponse(u));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole().name());
    }
}
