package az.dev.ticketingservice.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Setter
@Getter
public class CreateEventRequest {

    @NotBlank(message = "Event Title is Required")
    private String title;

    @NotBlank(message = "Event Description is Required")
    @Size(min = 10, message = "Event Description Must Be At Least 10 Characters")
    private String description;

    @NotBlank(message = "Event Venue is Required")
    private String venue;

    @NotNull(message = "Event Start Time is Required")
    @Future(message = "Event Start Time Must Be in the Future")
    private Instant startTime;

    @NotNull(message = "Event End Time is Required")
    @Future(message = "Event End Time Must Be in the Future")
    private Instant endTime;
}
