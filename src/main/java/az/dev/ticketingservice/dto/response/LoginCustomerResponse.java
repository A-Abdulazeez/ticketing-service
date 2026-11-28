package az.dev.ticketingservice.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginCustomerResponse {

    private String token;
    private String email;
}
