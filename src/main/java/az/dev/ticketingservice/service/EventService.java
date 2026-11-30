package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.CreateEventRequest;
import az.dev.ticketingservice.dto.response.CreateEventResponse;

import java.util.UUID;

public interface EventService {

    CreateEventResponse createEvent(CreateEventRequest request, UUID organizerId);
}
