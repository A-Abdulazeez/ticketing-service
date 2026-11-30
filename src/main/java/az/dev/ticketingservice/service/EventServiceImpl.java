package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.CreateEventRequest;
import az.dev.ticketingservice.dto.response.CreateEventResponse;
import az.dev.ticketingservice.entity.Event;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.EventException;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.EventRepository;
import az.dev.ticketingservice.repository.OrganizerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static az.dev.ticketingservice.util.Mapper.map;


@Service
public class EventServiceImpl implements EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private OrganizerRepository organizerRepository;


    @Override
    public CreateEventResponse createEvent(CreateEventRequest request, UUID organizerId) {
        if (eventRepository.existsByTitle(request.getTitle().trim().toLowerCase())) throw new EventException("Title already exists");
        Organizer organizer = organizerRepository.findById(organizerId).orElseThrow(() -> new UserException("Organizer not found"));
        if (organizer.getRole() != Role.ORGANIZER) throw new EventException("Only organizers can create events");
        if (!request.getEndTime().isAfter(request.getStartTime())) throw new EventException("Event end time must be after start time");


        Event event = map(request, organizer);
        Event createdEvent = eventRepository.save(event);

        return map(createdEvent);
    }
}
