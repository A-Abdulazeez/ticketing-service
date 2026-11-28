package az.dev.ticketingservice.integration;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.UserRepository;
import az.dev.ticketingservice.service.AuthService;
import az.dev.ticketingservice.service.JwtService;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class LoginIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    public void loginCustomer_withValidCredentials_shouldReturnValidJwtToken() {
        RegisterCustomerRequest registerRequest = new RegisterCustomerRequest();
        registerRequest.setFullName("Abdullahi Buruji");
        registerRequest.setEmail("az@gmail.com");
        registerRequest.setPassword("password123");
        authService.registerCustomer(registerRequest);

        User savedUser = userRepository.findByEmail("az@gmail.com").orElseThrow();

        LoginCustomerRequest loginRequest = new LoginCustomerRequest();
        loginRequest.setEmail("az@gmail.com");
        loginRequest.setPassword("password123");

        LoginCustomerResponse response = authService.loginCustomer(loginRequest);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertFalse(response.getToken().isBlank());
        assertEquals("az@gmail.com", response.getEmail());

        String token = response.getToken();
        assertTrue(jwtService.isTokenValid(token, savedUser.getEmail()));
        assertEquals(savedUser.getId(), jwtService.extractUserId(token));
        assertEquals(Role.CUSTOMER.name(), jwtService.extractRole(token));

        Claims claims = jwtService.extractAllClaims(token);
        assertFalse(claims.containsKey("password"));
        assertFalse(claims.containsKey("passwordHash"));
    }

    @Test
    public void loginCustomer_withWrongPassword_shouldThrowUserException() {
        RegisterCustomerRequest registerRequest = new RegisterCustomerRequest();
        registerRequest.setFullName("Abdullahi Buruji");
        registerRequest.setEmail("az@gmail.com");
        registerRequest.setPassword("password123");
        authService.registerCustomer(registerRequest);

        LoginCustomerRequest loginRequest = new LoginCustomerRequest();
        loginRequest.setEmail("az@gmail.com");
        loginRequest.setPassword("wrongpass123");

        assertThrows(UserException.class, () -> authService.loginCustomer(loginRequest));
    }

    @Test
    public void loginCustomer_whenUserDoesNotExist_shouldThrowUserException() {
        LoginCustomerRequest loginRequest = new LoginCustomerRequest();
        loginRequest.setEmail("nobody@gmail.com");
        loginRequest.setPassword("password123");

        assertThrows(UserException.class, () -> authService.loginCustomer(loginRequest));
    }
}
