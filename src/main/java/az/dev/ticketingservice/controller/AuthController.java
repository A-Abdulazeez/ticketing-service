package az.dev.ticketingservice.controller;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ticketing/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterCustomerResponse> registerCustomer(@Valid @RequestBody RegisterCustomerRequest registerCustomerRequest) {
        RegisterCustomerResponse response = authService.registerCustomer(registerCustomerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginCustomerResponse> loginCustomer(@Valid @RequestBody LoginCustomerRequest loginCustomerRequest) {
        LoginCustomerResponse response = authService.loginCustomer(loginCustomerRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }



}
