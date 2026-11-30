package az.dev.ticketingservice.dto.response;

import az.dev.ticketingservice.enums.EventStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Setter
@Getter
public class CreateEventResponse {

    private UUID id;
    private String title;
    private String description;
    private String venue;
    private Instant startTime;
    private Instant endTime;
    private UUID organizerId;
    private EventStatus eventStatus;
}
