package az.dev.ticketingservice.util;

import az.dev.ticketingservice.dto.request.LoginCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.Role;

public class Mapper {

    public static User map(RegisterCustomerRequest request){
        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setFullName(request.getFullName());
        user.setRole(Role.CUSTOMER);

        return user;
    }

    public static RegisterCustomerResponse map(User user){
        RegisterCustomerResponse response = new RegisterCustomerResponse();
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());

        return response;
    }

    public static LoginCustomerResponse map(User user, String token){
        LoginCustomerResponse response = new LoginCustomerResponse();
        response.setToken(token);
        response.setEmail(user.getEmail());

        return response;
    }
}
