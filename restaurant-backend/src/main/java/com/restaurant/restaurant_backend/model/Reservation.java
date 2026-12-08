// Reservation.java
package com.restaurant.restaurant_backend.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
@Data @NoArgsConstructor @AllArgsConstructor
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @Column(nullable = false, unique = true, length = 30)
    private String reservationCode;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id", nullable = false)
    private DiningTable diningTable;

    @NotNull(message = "Reservation date is required")
    @Column(nullable = false)
    private LocalDate reservationDate;

    @NotNull(message = "Start time is required")
    @Column(nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(nullable = false)
    private LocalTime endTime;

    @NotNull @Min(value = 1, message = "At least 1 guest required")
    @Column(nullable = false)
    private Integer guestCount;

    @Column(nullable = false)
    private String status = "CONFIRMED";
    private String transactionId;

    private String paymentMethod;

    private String paymentStatus = "PENDING";
    
    private String specialRequest;
}