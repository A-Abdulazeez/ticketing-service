package az.dev.ticketingservice.repository;

import az.dev.ticketingservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EventRepository extends JpaRepository<Event, UUID> {

    boolean existsByTitle(String title);
}
