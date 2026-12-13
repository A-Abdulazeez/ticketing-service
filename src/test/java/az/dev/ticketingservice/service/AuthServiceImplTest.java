package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.LoginOrganizerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.LoginOrganizerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterOrganizerResponse;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.OrganizerRepository;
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
    private OrganizerRepository organizerRepository;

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

    @Test
    public void registerOrganizer_withValidRequest_shouldRegisterOrganizerWithOrganizerRole() {
        RegisterOrganizerRequest request = new RegisterOrganizerRequest();
        request.setFullName("organizer name");
        request.setEmail("org@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("org@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(organizerRepository.save(any(Organizer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterOrganizerResponse response = authService.registerOrganizer(request);

        assertEquals("organizer name", response.getFullName());
        assertEquals("org@gmail.com", response.getEmail());
        assertEquals(Role.ORGANIZER, response.getRole());

    }

    @Test
    public void registerOrganizer_whenEmailAlreadyExists_shouldThrowUserException() {
        RegisterOrganizerRequest request = new RegisterOrganizerRequest();
        request.setFullName("organizer name");
        request.setEmail("org@gmail.com");
        request.setPassword("password123");

        when(userRepository.existsByEmail("org@gmail.com")).thenReturn(true);

        assertThrows(UserException.class, () -> authService.registerOrganizer(request));

    }

    @Test
    public void loginOrganizer_withValidCredentials_shouldReturnTokenAndEmail() {
        LoginOrganizerRequest request = new LoginOrganizerRequest();
        request.setEmail("  ORG@Gmail.com ");
        request.setPassword("password123");

        Organizer organizer = new Organizer();
        organizer.setId(UUID.randomUUID());
        organizer.setEmail("org@gmail.com");
        organizer.setPasswordHash("hashedPassword");
        organizer.setRole(Role.ORGANIZER);

        when(organizerRepository.findByEmail("org@gmail.com")).thenReturn(Optional.of(organizer));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtService.generateToken(organizer)).thenReturn("jwt-token");

        LoginOrganizerResponse response = authService.loginOrganizer(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("org@gmail.com", response.getEmail());
        verify(jwtService).generateToken(organizer);
    }

    @Test
    public void loginOrganizer_whenOrganizerNotFound_shouldThrowUserException() {
        LoginOrganizerRequest request = new LoginOrganizerRequest();
        request.setEmail("missing@gmail.com");
        request.setPassword("password123");

        when(organizerRepository.findByEmail("missing@gmail.com")).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> authService.loginOrganizer(request));
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    public void loginOrganizer_whenWrongPassword_shouldThrowUserException() {
        LoginOrganizerRequest request = new LoginOrganizerRequest();
        request.setEmail("org@gmail.com");
        request.setPassword("wrongPassword");

        Organizer organizer = new Organizer();
        organizer.setId(UUID.randomUUID());
        organizer.setEmail("org@gmail.com");
        organizer.setPasswordHash("hashedPassword");
        organizer.setRole(Role.ORGANIZER);

        when(organizerRepository.findByEmail("org@gmail.com")).thenReturn(Optional.of(organizer));
        when(passwordEncoder.matches("wrongPassword", "hashedPassword")).thenReturn(false);

        assertThrows(UserException.class, () -> authService.loginOrganizer(request));
        verify(jwtService, never()).generateToken(any());
    }
}