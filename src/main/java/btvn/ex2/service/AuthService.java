package btvn.ex2.service;

import btvn.ex2.dto.AuthResponse;
import btvn.ex2.dto.LoginRequest;
import btvn.ex2.dto.RegisterRequest;
import btvn.ex2.entity.User;
import btvn.ex2.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public String register(
            RegisterRequest request) {

        if (userRepository.existsByEmail(
                request.getEmail())) {

            throw new RuntimeException(
                    "Email already exists");
        }

        User user = User.builder()
                .phone(request.getPhone())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .role("ROLE_USER")
                .build();

        userRepository.save(user);

        return "Register Success";
    }

    public AuthResponse login(
            LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        String accessToken =
                jwtService.generateToken(
                        request.getEmail());

        String refreshToken =
                jwtService.generateToken(
                        request.getEmail());

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }
}