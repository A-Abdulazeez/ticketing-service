package az.dev.ticketingservice.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "organizers")
@Setter
@Getter
public class Organizer extends User {
}
