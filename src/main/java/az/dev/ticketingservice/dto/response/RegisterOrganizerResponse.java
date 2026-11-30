package az.dev.ticketingservice.dto.response;

import az.dev.ticketingservice.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterOrganizerResponse {
    private String fullName;
    private String email;
    private Role role;
}
