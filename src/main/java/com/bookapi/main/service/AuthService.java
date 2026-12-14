package com.bookapi.main.service;

import com.bookapi.main.dto.auth.AuthResponse;
import com.bookapi.main.dto.auth.LoginRequest;
import com.bookapi.main.dto.auth.PasswordChangeRequest;
import com.bookapi.main.dto.user.UserCreateDto;
import com.bookapi.main.dto.user.UserResponseDto;
import com.bookapi.main.dto.user.UserUpdateDto;
import com.bookapi.main.entity.User;
import com.bookapi.main.mapper.UserMapper;
import com.bookapi.main.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Implements registration, credential verification, and current-user lookup. */
@Service
public class AuthService {

    private static final int MAX_PASSWORD_BYTES = 72;

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /** Supplies persistence, mapping, password hashing, and token issuance dependencies. */
    public AuthService(
            UserRepository userRepository,
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Validates and stores a new account with a normalized email and BCrypt hash. */
    @Transactional
    public AuthResponse register(UserCreateDto request) {
        validatePasswordLength(request.getPassword());
        String email = normalizeEmail(request.getEmail());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }

        User user = User.create(
                request.getName().trim(),
                email,
                passwordEncoder.encode(request.getPassword())
        );
        try {
            return createResponse(userRepository.save(user));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        }
    }

    /** Checks the supplied credentials and returns a newly issued access token. */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        validatePasswordLength(request.password());
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .filter(account -> passwordEncoder.matches(request.password(), account.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return createResponse(user);
    }

    /** Finds the account identified by a verified token subject. */
    @Transactional(readOnly = true)
    public UserResponseDto getCurrentUser(Long userId) {
        return userMapper.toResponseDto(userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found")));
    }

    /** Updates the display name for the account identified by a verified token subject. */
    @Transactional
    public UserResponseDto updateCurrentUser(Long userId, UserUpdateDto request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.updateName(request.name().trim());
        return userMapper.toResponseDto(userRepository.saveAndFlush(user));
    }

    /** Verifies the current password and replaces it with a BCrypt hash. */
    @Transactional
    public void changeCurrentPassword(Long userId, PasswordChangeRequest request) {
        validatePasswordLength(request.currentPassword());
        validatePasswordLength(request.newPassword());
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        user.updatePasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.saveAndFlush(user);
    }

    /** Builds the common response containing the token and a safe user DTO. */
    private AuthResponse createResponse(User user) {
        return new AuthResponse(
                jwtService.issueToken(user.getId(), user.getEmail()),
                "Bearer",
                jwtService.expirationSeconds(),
                userMapper.toResponseDto(user)
        );
    }

    /** Trims whitespace and lowercases email addresses consistently. */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    /** Enforces BCrypt's maximum supported input length in UTF-8 bytes. */
    private void validatePasswordLength(String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > MAX_PASSWORD_BYTES) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must not exceed 72 UTF-8 bytes");
        }
    }
}
