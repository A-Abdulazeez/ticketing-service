package az.dev.ticketingservice.integration;

import az.dev.ticketingservice.dto.request.CreateEventRequest;
import az.dev.ticketingservice.dto.request.RegisterCustomerRequest;
import az.dev.ticketingservice.dto.request.RegisterOrganizerRequest;
import az.dev.ticketingservice.dto.response.CreateEventResponse;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.entity.User;
import az.dev.ticketingservice.enums.EventStatus;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.OrganizerRepository;
import az.dev.ticketingservice.repository.UserRepository;
import az.dev.ticketingservice.service.AuthService;
import az.dev.ticketingservice.service.EventService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class EventIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private EventService eventService;

    @Autowired
    private OrganizerRepository organizerRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void createEvent_byRegisteredOrganizer_shouldPersistEvent() {
        RegisterOrganizerRequest organizerRequest = new RegisterOrganizerRequest();
        organizerRequest.setFullName("Organizer One");
        organizerRequest.setEmail("org@gmail.com");
        organizerRequest.setPassword("password123");
        authService.registerOrganizer(organizerRequest);

        Organizer organizer = organizerRepository.findByEmail("org@gmail.com").orElseThrow();

        CreateEventRequest eventRequest = new CreateEventRequest();
        eventRequest.setTitle("Tech Conf");
        eventRequest.setDescription("Annual technology conference");
        eventRequest.setVenue("Main Hall");
        eventRequest.setStartTime(Instant.parse("2026-12-10T09:00:00Z"));
        eventRequest.setEndTime(Instant.parse("2026-12-10T17:00:00Z"));

        CreateEventResponse response = eventService.createEvent(eventRequest, organizer.getId());

        assertNotNull(response.getId());
        assertEquals("Tech Conf", response.getTitle());
        assertEquals(organizer.getId(), response.getOrganizerId());
        assertEquals(EventStatus.DRAFT, response.getEventStatus());
    }

    @Test
    public void createEvent_byCustomer_shouldThrowUserException() {
        RegisterCustomerRequest customerRequest = new RegisterCustomerRequest();
        customerRequest.setFullName("Customer One");
        customerRequest.setEmail("cust@gmail.com");
        customerRequest.setPassword("password123");
        authService.registerCustomer(customerRequest);

        User customer = userRepository.findByEmail("cust@gmail.com").orElseThrow();

        CreateEventRequest eventRequest = new CreateEventRequest();
        eventRequest.setTitle("Tech Conf");
        eventRequest.setDescription("Annual technology conference");
        eventRequest.setVenue("Main Hall");
        eventRequest.setStartTime(Instant.parse("2026-12-10T09:00:00Z"));
        eventRequest.setEndTime(Instant.parse("2026-12-10T17:00:00Z"));

        assertThrows(UserException.class, () -> eventService.createEvent(eventRequest, customer.getId()));
    }
}
