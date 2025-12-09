package com.example.customersupportticketing.controller;

import com.example.customersupportticketing.dto.TicketCreateRequest;
import com.example.customersupportticketing.dto.TicketResponse;
import com.example.customersupportticketing.dto.TicketUpdateRequest;
import com.example.customersupportticketing.service.TicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {





        private final TicketService ticketService;

        // User raise ticket
        @PostMapping
        public ResponseEntity<TicketResponse> createTicket(
                @Valid @RequestBody TicketCreateRequest request,
                Authentication authentication) {

            return ResponseEntity.ok(
                    ticketService.createTicket(request, authentication)
            );
        }

        // User own tickets
        @GetMapping("/my")
        public ResponseEntity<List<TicketResponse>> myTickets(Authentication authentication) {
            return ResponseEntity.ok(ticketService.getMyTickets(authentication));
        }

        // Agent: see assigned tickets
        @GetMapping("/assigned")
        public ResponseEntity<List<TicketResponse>> assignedTickets(Authentication authentication) {
            return ResponseEntity.ok(ticketService.getAssignedTickets(authentication));
        }

        // Agent: see all tickets
        @GetMapping
        public ResponseEntity<List<TicketResponse>> allTickets(Authentication authentication) {
            return ResponseEntity.ok(ticketService.getAllTickets(authentication));
        }

        // Update ticket (user can edit own, agent can edit any)
        @PutMapping("/{id}")
        public ResponseEntity<TicketResponse> updateTicket(
                @PathVariable Long id,
                @RequestBody TicketUpdateRequest request,
                Authentication authentication) {

            return ResponseEntity.ok(
                    ticketService.updateTicket(id, request, authentication)
            );
        }
    }



