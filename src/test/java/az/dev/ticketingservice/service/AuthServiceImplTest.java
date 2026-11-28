package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    public void registerCustomer_withValidRequest_shouldRegisterCustomer() {
        RegisterCustomerRequest request = new RegisterCustomerRequest();
        request.setFullName("test full name");
        request.setEmail("az@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterCustomerResponse response = authService.registerCustomer(request);
        assertEquals(request.getFullName(), response.getFullName());
        assertEquals(request.getEmail(), response.getEmail());

        verify(userRepository).save(any(User.class));

    }

    @Test
    public void registerCustomer_whenEmailAlreadyExists_shouldThrowUserException() {
        RegisterCustomerRequest request = new RegisterCustomerRequest();
        request.setFullName("test full name");
        request.setEmail("az@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);
        assertThrows(UserException.class, () -> authService.registerCustomer(request));
    }

    @Test
    public void loginCustomer_withValidCredentials_shouldReturnTokenAndEmail() {
        LoginCustomerRequest request = new LoginCustomerRequest();
        request.setEmail("  AZ@Gmail.com ");
        request.setPassword("password123");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("az@gmail.com");
        user.setPasswordHash("hashedPassword");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("az@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("jwt-token");

        LoginCustomerResponse response = authService.loginCustomer(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("az@gmail.com", response.getEmail());
    }

    @Test
    public void loginCustomer_whenUserNotFound_shouldThrowUserException() {
        LoginCustomerRequest request = new LoginCustomerRequest();
        request.setEmail("missing@gmail.com");
        request.setPassword("password123");

        when(userRepository.findByEmail("missing@gmail.com")).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> authService.loginCustomer(request));
    }

    @Test
    public void loginCustomer_whenWrongPassword_shouldThrowUserException() {
        LoginCustomerRequest request = new LoginCustomerRequest();
        request.setEmail("az@gmail.com");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("az@gmail.com");
        user.setPasswordHash("hashedPassword");
        user.setRole(Role.CUSTOMER);

        when(userRepository.findByEmail("az@gmail.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        assertThrows(UserException.class, () -> authService.loginCustomer(request));
    }
}