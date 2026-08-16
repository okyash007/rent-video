package com.rentvideo.service;

import com.rentvideo.dto.AuthResponse;
import com.rentvideo.dto.LoginRequest;
import com.rentvideo.dto.RegisterRequest;
import com.rentvideo.dto.UserResponse;
import com.rentvideo.exception.ResourceAlreadyExistsException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.model.Role;
import com.rentvideo.model.User;
import com.rentvideo.repository.UserRepository;
import com.rentvideo.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        registerRequest = new RegisterRequest(
                "user@example.com",
                "Password123",
                "Jane",
                "Doe",
                null
        );
    }

    @Test
    @DisplayName("Should successfully register user with default CUSTOMER role when role is null")
    void registerUser_DefaultRoleCustomer_Success() {
        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPasswordHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = authService.registerUser(registerRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Jane", response.getFirstName());
        assertEquals("Doe", response.getLastName());
        assertEquals(Role.CUSTOMER, response.getRole());

        verify(userRepository, times(1)).save(any(User.class));
        verify(passwordEncoder, times(1)).encode("Password123");
    }

    @Test
    @DisplayName("Should successfully register user with ADMIN role when explicitly requested")
    void registerUser_ExplicitAdminRole_Success() {
        registerRequest.setRole("ADMIN");
        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPasswordHash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(2L);
            return user;
        });

        UserResponse response = authService.registerUser(registerRequest);

        assertNotNull(response);
        assertEquals(Role.ADMIN, response.getRole());
    }

    @Test
    @DisplayName("Should throw ResourceAlreadyExistsException when email already registered")
    void registerUser_DuplicateEmail_ThrowsException() {
        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(true);

        assertThrows(ResourceAlreadyExistsException.class, () -> authService.registerUser(registerRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException when invalid role provided")
    void registerUser_InvalidRole_ThrowsException() {
        registerRequest.setRole("SUPERUSER");
        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> authService.registerUser(registerRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should successfully authenticate user and return JWT token on login")
    void login_ValidCredentials_Success() {
        LoginRequest loginRequest = new LoginRequest("user@example.com", "Password123");
        Authentication auth = mock(Authentication.class);
        User user = new User("user@example.com", "encodedHash", "Jane", "Doe", Role.CUSTOMER);
        user.setId(1L);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtTokenProvider.generateToken(auth)).thenReturn("sample.jwt.token");
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

        AuthResponse authResponse = authService.login(loginRequest);

        assertNotNull(authResponse);
        assertEquals("sample.jwt.token", authResponse.getToken());
        assertEquals("Bearer", authResponse.getTokenType());
        assertEquals("user@example.com", authResponse.getUser().getEmail());
    }

    @Test
    @DisplayName("Should throw exception when invalid credentials provided on login")
    void login_InvalidCredentials_ThrowsException() {
        LoginRequest loginRequest = new LoginRequest("user@example.com", "WrongPassword");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authService.login(loginRequest));
    }

    @Test
    @DisplayName("Should get current user successfully when user exists")
    void getCurrentUser_UserExists_Success() {
        User user = new User("user@example.com", "hash", "Jane", "Doe", Role.CUSTOMER);
        user.setId(1L);
        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));

        UserResponse response = authService.getCurrentUser("user@example.com");

        assertNotNull(response);
        assertEquals("user@example.com", response.getEmail());
        assertEquals("Jane", response.getFirstName());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when user does not exist")
    void getCurrentUser_UserNotFound_ThrowsException() {
        when(userRepository.findByEmailIgnoreCase(anyString())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.getCurrentUser("unknown@example.com"));
    }
}
