package com.example.bookreservation.model;

import jakarta.persistence.*;
import lombok.Data;


import java.time.OffsetDateTime;

@Entity
@Data
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "reserved_from", nullable = false)
    private OffsetDateTime reservedFrom;

    @Column(name = "reserved_to", nullable = false)
    private OffsetDateTime reservedTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @Version
    private Long version;
}