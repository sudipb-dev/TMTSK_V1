package com.tmtsk.login.service;

import com.tmtsk.common.exception.BusinessException;
import com.tmtsk.common.exception.ResourceNotFoundException;
import com.tmtsk.login.config.JwtTokenProvider;
import com.tmtsk.login.dto.LoginRequest;
import com.tmtsk.login.dto.LoginResponse;
import com.tmtsk.login.dto.RegistrationRequest;
import com.tmtsk.login.entity.User;
import com.tmtsk.login.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Login Service
 * Handles user authentication and registration
 */
@Service
public class LoginService {

    private static final Logger log = LoggerFactory.getLogger(LoginService.class);

    private final UserRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final PasswordEncoder passwordEncoder;

    public LoginService(UserRepository userRepository, JwtTokenProvider tokenProvider, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticate user and generate JWT token
     */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    log.warn("User not found: {}", request.getUsername());
                    return new ResourceNotFoundException("User", "username", request.getUsername());
                });

        if (!user.getIsActive()) {
            log.warn("User account is inactive: {}", request.getUsername());
            throw new BusinessException("USER_INACTIVE", "User account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Invalid password for user: {}", request.getUsername());
            throw new BusinessException("INVALID_PASSWORD", "Invalid username or password");
        }

        String token = tokenProvider.generateToken(user.getUsername(), user.getId());
        String refreshToken = tokenProvider.generateRefreshToken(user.getUsername(), user.getId());

        log.info("User {} logged in successfully", request.getUsername());

        // Build response without Lombok builders
        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setFirstName(user.getFirstName());
        userInfo.setLastName(user.getLastName());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(tokenProvider.getTokenExpiration());
        response.setTokenType("Bearer");
        response.setUser(userInfo);

        return response;
    }

    /**
     * Register new user
     */
    @Transactional
    public LoginResponse register(RegistrationRequest request) {
        log.info("Registration attempt for user: {}", request.getUsername());

        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Username already exists: {}", request.getUsername());
            throw new BusinessException("USERNAME_EXISTS", "Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BusinessException("EMAIL_EXISTS", "Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setIsActive(true);

        user = userRepository.save(user);
        log.info("User registered successfully: {}", request.getUsername());

        String token = tokenProvider.generateToken(user.getUsername(), user.getId());
        String refreshToken = tokenProvider.generateRefreshToken(user.getUsername(), user.getId());

        LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setEmail(user.getEmail());
        userInfo.setFirstName(user.getFirstName());
        userInfo.setLastName(user.getLastName());

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn(tokenProvider.getTokenExpiration());
        response.setTokenType("Bearer");
        response.setUser(userInfo);

        return response;
    }
}