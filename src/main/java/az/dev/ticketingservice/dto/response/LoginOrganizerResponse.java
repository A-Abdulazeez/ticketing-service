package az.dev.ticketingservice.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginOrganizerResponse {

    private String token;
    private String email;
}
