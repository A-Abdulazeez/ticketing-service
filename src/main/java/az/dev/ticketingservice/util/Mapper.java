package az.dev.ticketingservice.util;

import az.dev.ticketingservice.dto.request.CreateEventRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.CreateEventResponse;
import az.dev.ticketingservice.dto.response.LoginCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterCustomerResponse;
import az.dev.ticketingservice.dto.response.RegisterOrganizerResponse;
import az.dev.ticketingservice.entity.Event;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.EventStatus;
import az.dev.ticketingservice.enums.Role;

import java.util.UUID;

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

    public static Organizer map(RegisterOrganizerRequest request){
        Organizer organizer = new Organizer();
        organizer.setEmail(request.getEmail().trim().toLowerCase());
        organizer.setFullName(request.getFullName());
        organizer.setRole(Role.ORGANIZER);

        return organizer;
    }

    public static RegisterOrganizerResponse map(Organizer organizer){
        RegisterOrganizerResponse response = new RegisterOrganizerResponse();
        response.setEmail(organizer.getEmail());
        response.setFullName(organizer.getFullName());
        response.setRole(organizer.getRole());

        return response;
    }

    public static Event map(CreateEventRequest request, Organizer organizer){
        Event event = new Event();
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setStartTime(request.getStartTime());
        event.setEndTime(request.getEndTime());
        event.setVenue(request.getVenue());
        event.setOrganizer(organizer);

        return event;
    }

    public static CreateEventResponse map(Event event){
        CreateEventResponse response = new CreateEventResponse();
        response.setEventStatus(event.getStatus());
        response.setDescription(event.getDescription());
        response.setStartTime(event.getStartTime());
        response.setEndTime(event.getEndTime());
        response.setVenue(event.getVenue());
        response.setId(event.getId());
        response.setTitle(event.getTitle());
        response.setOrganizerId(event.getOrganizer().getId());


        return response;
    }
}
