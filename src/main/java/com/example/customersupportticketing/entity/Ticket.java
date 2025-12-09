package com.example.customersupportticketing.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name="tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)

    private Long id;
    private String subject;

    @Column(length=2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // User who raised ticket
    @ManyToOne
    @JoinColumn(name = "created_by_id")
    private User createdBy;

    // Support agent assigned (optional)
    @ManyToOne
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;
}





