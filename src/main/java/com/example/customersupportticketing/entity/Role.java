package com.example.customersupportticketing.entity;


import jakarta.persistence.*;
import lombok.*;

@AllArgsConstructor
@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name="roles")
@Builder
public class Role {
    @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(unique = true)
        private String name; // ROLE_USER, ROLE_AGENT
    }
