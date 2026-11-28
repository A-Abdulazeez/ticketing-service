package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;

public interface AuthService {

    RegisterCustomerResponse registerCustomer(RegisterCustomerRequest request);
    LoginCustomerResponse loginCustomer(LoginCustomerRequest request);
}
