package az.dev.ticketingservice.integration;

import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterOrganizerResponse;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.OrganizerRepository;
import az.dev.ticketingservice.repository.UserRepository;
import az.dev.ticketingservice.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class RegistrationIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrganizerRepository organizerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthService authService;

    @Test
    public void registerCustomer_withValidRequest_shouldPersistCustomerWithHashedPassword() {
        RegisterCustomerRequest request = new RegisterCustomerRequest();
        request.setFullName("Abdulllahi Buruji");
        request.setEmail("az@gmail.com");
        request.setPassword("password123");

        RegisterCustomerResponse response = authService.registerCustomer(request);
        User savedUser = userRepository.findByEmail(request.getEmail()).orElseThrow();

        assertNotEquals(request.getPassword(), savedUser.getPasswordHash());
        assertTrue(passwordEncoder.matches(request.getPassword(), savedUser.getPasswordHash()));
        assertEquals(request.getEmail(), savedUser.getEmail());
        assertEquals(request.getFullName(), savedUser.getFullName());

    }

    @Test
    public void registerCustomer_whenEmailAlreadyExists_shouldThrowUserException() {
        RegisterCustomerRequest request = new RegisterCustomerRequest();
        request.setFullName("Abdulllahi Buruji");
        request.setEmail("az@gmail.com");
        request.setPassword("password123");
        authService.registerCustomer(request);

        RegisterCustomerRequest request2 = new RegisterCustomerRequest();
        request2.setFullName("Abdulllahi Buruji");
        request2.setEmail("az@gmail.com");
        request2.setPassword("password123");
        assertThrows(UserException.class, () -> authService.registerCustomer(request2));}

    @Test
    public void registerCustomer_withValidRequest_shouldGenerateIdAndCreatedAt() {
        RegisterCustomerRequest request = new RegisterCustomerRequest();
        request.setFullName("Abdulllahi Buruji");
        request.setEmail("az@gmail.com");
        request.setPassword("password123");
        authService.registerCustomer(request);

        User savedUser = userRepository.findByEmail(request.getEmail()).orElseThrow();
        assertNotNull(savedUser.getId());
        assertNotNull(savedUser.getCreatedAt());
        assertEquals(Role.CUSTOMER, savedUser.getRole());

    }

    @Test
    public void registerOrganizer_withValidRequest_shouldPersistOrganizerWithOrganizerRole() {
        RegisterOrganizerRequest request = new RegisterOrganizerRequest();
        request.setFullName("Organizer One");
        request.setEmail("organizer@gmail.com");
        request.setPassword("password123");

        RegisterOrganizerResponse response = authService.registerOrganizer(request);
        Organizer savedOrganizer = organizerRepository.findByEmail("organizer@gmail.com").orElseThrow();

        assertEquals(Role.ORGANIZER, response.getRole());
        assertEquals(Role.ORGANIZER, savedOrganizer.getRole());
        assertTrue(passwordEncoder.matches("password123", savedOrganizer.getPasswordHash()));
        assertNotNull(savedOrganizer.getId());
        assertNotNull(savedOrganizer.getCreatedAt());
    }
}
