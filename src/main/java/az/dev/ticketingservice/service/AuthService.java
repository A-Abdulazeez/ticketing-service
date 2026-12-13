package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.LoginOrganizerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.LoginOrganizerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterOrganizerResponse;

public interface AuthService {

    RegisterCustomerResponse registerCustomer(RegisterCustomerRequest request);
    RegisterOrganizerResponse registerOrganizer(RegisterOrganizerRequest request);
    LoginCustomerResponse loginCustomer(LoginCustomerRequest request);
    LoginOrganizerResponse loginOrganizer(LoginOrganizerRequest request);
}
