package az.dev.ticketingservice.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterCustomerResponse {
    private String fullName;
    private String email;
}
