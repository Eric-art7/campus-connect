package com.campusconnect.service;

import com.campusconnect.dto.AuthResponse;
import com.campusconnect.dto.LoginRequest;
import com.campusconnect.dto.RegisterRequest;
import com.campusconnect.model.Role;
import com.campusconnect.model.RoleName;
import com.campusconnect.repository.RoleRepository;
import com.campusconnect.repository.UserRepository;
import com.campusconnect.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsServiceImpl userDetailsService;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository, roleRepository, passwordEncoder, jwtService, authenticationManager, userDetailsService);
    }

    @Test
    void register_createsUserWithEncodedPasswordAndReturnsToken() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Ada Lovelace");
        request.setEmail("ada@campus.edu");
        request.setPassword("password123");

        when(userRepository.existsByEmail("ada@campus.edu")).thenReturn(false);
        when(roleRepository.findByName(RoleName.STUDENT))
                .thenReturn(Optional.of(Role.builder().id(1L).name(RoleName.STUDENT).build()));

        UserDetails fakeDetails = org.springframework.security.core.userdetails.User
                .withUsername("ada@campus.edu").password("hash").authorities("ROLE_STUDENT").build();
        when(userDetailsService.loadUserByUsername("ada@campus.edu")).thenReturn(fakeDetails);
        when(jwtService.generateToken(fakeDetails)).thenReturn("fake-jwt");

        AuthResponse response = authService.register(request);

        assertThat(response.getToken()).isEqualTo("fake-jwt");
        assertThat(response.getEmail()).isEqualTo("ada@campus.edu");
        assertThat(response.getFullName()).isEqualTo("Ada Lovelace");

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("ada@campus.edu")
                        && passwordEncoder.matches("password123", user.getPasswordHash())
                        && !user.getPasswordHash().equals("password123") // never stored in plaintext
        ));
    }

    @Test
    void register_rejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Ada");
        request.setEmail("ada@campus.edu");
        request.setPassword("password123");

        when(userRepository.existsByEmail("ada@campus.edu")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already registered");

        verify(userRepository, never()).save(any());
    }

    @Test
    void login_withBadCredentials_propagatesAuthenticationException() {
        LoginRequest request = new LoginRequest();
        request.setEmail("ada@campus.edu");
        request.setPassword("wrong-password");

        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad creds"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }
}
