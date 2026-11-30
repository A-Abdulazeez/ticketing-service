package az.dev.ticketingservice.service;

import az.dev.ticketingservice.dto.request.CreateEventRequest;
import az.dev.ticketingservice.dto.response.CreateEventResponse;
import az.dev.ticketingservice.entity.Event;
import az.dev.ticketingservice.entity.Organizer;
import az.dev.ticketingservice.enums.EventStatus;
import az.dev.ticketingservice.enums.Role;
import az.dev.ticketingservice.exception.EventException;
import az.dev.ticketingservice.exception.UserException;
import az.dev.ticketingservice.repository.EventRepository;
import az.dev.ticketingservice.repository.OrganizerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EventServiceImplTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private OrganizerRepository organizerRepository;

    @InjectMocks
    private EventServiceImpl eventService;

    private UUID organizerId;
    private Organizer organizer;
    private CreateEventRequest request;

    @BeforeEach
    void setUp() {
        organizerId = UUID.randomUUID();
        organizer = new Organizer();
        organizer.setId(organizerId);
        organizer.setEmail("az@gmail.com");
        organizer.setRole(Role.ORGANIZER);

        request = new CreateEventRequest();
        request.setTitle("Spida mon");
        request.setDescription("Spida mon in da spidey verse");
        request.setVenue("My Parlor");
        request.setStartTime(Instant.parse("2026-12-10T09:00:00Z"));
        request.setEndTime(Instant.parse("2026-12-10T17:00:00Z"));
    }

    @Test
    public void createEvent_withValidRequest_shouldCreateEvent() {
        when(eventRepository.existsByTitle("spida mon")).thenReturn(false);
        when(organizerRepository.findById(organizerId)).thenReturn(Optional.of(organizer));
        when(eventRepository.save(any(Event.class)))
                .thenAnswer(invocation -> {
                    Event saved = invocation.getArgument(0);
                    saved.setId(UUID.randomUUID());
                    return saved;
                });

        CreateEventResponse response = eventService.createEvent(request, organizerId);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("Spida mon", response.getTitle());
        assertEquals("Spida mon in da spidey verse", response.getDescription());
        assertEquals("My Parlor", response.getVenue());
        assertEquals(request.getStartTime(), response.getStartTime());
        assertEquals(request.getEndTime(), response.getEndTime());
        assertEquals(organizerId, response.getOrganizerId());
        assertEquals(EventStatus.DRAFT, response.getEventStatus());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    public void createEvent_whenTitleAlreadyExists_shouldThrowEventException() {
        when(eventRepository.existsByTitle("spida mon")).thenReturn(true);

        assertThrows(EventException.class, () -> eventService.createEvent(request, organizerId));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    public void createEvent_whenOrganizerNotFound_shouldThrowUserException() {
        when(eventRepository.existsByTitle("spida mon")).thenReturn(false);
        when(organizerRepository.findById(organizerId)).thenReturn(Optional.empty());

        assertThrows(UserException.class, () -> eventService.createEvent(request, organizerId));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    public void createEvent_whenUserDoesNotHaveOrganizerRole_shouldThrowEventException() {
        organizer.setRole(Role.CUSTOMER);
        when(eventRepository.existsByTitle("spida mon")).thenReturn(false);
        when(organizerRepository.findById(organizerId)).thenReturn(Optional.of(organizer));

        assertThrows(EventException.class, () -> eventService.createEvent(request, organizerId));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    public void createEvent_whenEndTimeIsNotAfterStartTime_shouldThrowEventException() {
        request.setEndTime(request.getStartTime().minusSeconds(3600));
        when(eventRepository.existsByTitle("spida mon")).thenReturn(false);
        when(organizerRepository.findById(organizerId)).thenReturn(Optional.of(organizer));

        assertThrows(EventException.class, () -> eventService.createEvent(request, organizerId));
        verify(eventRepository, never()).save(any(Event.class));
    }
}
