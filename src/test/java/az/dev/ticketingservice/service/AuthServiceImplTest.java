package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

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



}