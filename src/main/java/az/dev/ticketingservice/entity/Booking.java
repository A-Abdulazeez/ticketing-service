package az.dev.ticketingservice.entity;

import az.dev.ticketingservice.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "bookings",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_booking_user_idempotency_key",
                        columnNames = {"user_id", "idempotency_key"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_booking_status_expires_at",
                        columnList = "status, expires_at"
                ),
                @Index(
                        name = "idx_booking_user_id",
                        columnList = "user_id"
                )
        }
)
@Getter
@Setter
public class Booking {

    @Id
    @UuidGenerator
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status =  BookingStatus.PENDING;

    @Column(nullable = false, name= "idempotency_key")
    private String idempotencyKey;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(
            name = "total_amount",
            nullable = false,
            precision = 12,
            scale = 2
    )    private BigDecimal totalAmount;

    @Column(nullable = false)
    private Instant expiresAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name= "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name= "event_id")
    private Event event;

    @Version
    @Column(nullable = false)
    private Long version;

    @PrePersist
    public void onCreate() {
        this.createdAt = Instant.now();
    }
}
