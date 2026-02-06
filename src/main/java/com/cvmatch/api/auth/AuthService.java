package com.cvmatch.api.auth;

import com.cvmatch.api.auth.dto.AuthResponse;
import com.cvmatch.api.auth.dto.LoginRequest;
import com.cvmatch.api.auth.dto.RegisterRequest;
import com.cvmatch.api.common.Uuid;
import com.cvmatch.api.security.JwtService;
import com.cvmatch.api.user.UserEntity;
import com.cvmatch.api.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.email().toLowerCase())) {
            throw new IllegalArgumentException("Email already registered");
        }

        UserEntity user = new UserEntity();
        user.setId(Uuid.newUuid());
        user.setEmail(req.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setCreatedAt(Instant.now());
        userRepository.save(user);

        String token = jwtService.createToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getEmail());
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email().toLowerCase(), req.password())
        );

        UserEntity user = userRepository.findByEmail(req.email().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String token = jwtService.createToken(user.getId(), user.getEmail());
        return new AuthResponse(token, user.getEmail());
    }
}
