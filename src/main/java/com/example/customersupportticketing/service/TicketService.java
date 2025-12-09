package com.example.customersupportticketing.service;

import com.example.customersupportticketing.dto.TicketCreateRequest;
import com.example.customersupportticketing.dto.TicketResponse;
import com.example.customersupportticketing.dto.TicketUpdateRequest;
import com.example.customersupportticketing.entity.Ticket;
import com.example.customersupportticketing.entity.TicketStatus;
import com.example.customersupportticketing.entity.User;
import com.example.customersupportticketing.repository.TicketRepository;
import com.example.customersupportticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    private User getCurrentUser(Authentication auth) {
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private boolean isAgent(User user) {
        return user.getRoles().stream()
                .anyMatch(r -> r.getName().equals("ROLE_AGENT") || r.getName().equals("ROLE_ADMIN"));
    }

    public TicketResponse createTicket(TicketCreateRequest req, Authentication auth) {
        User current = getCurrentUser(auth);

        Ticket ticket = Ticket.builder()
                .subject(req.getSubject())
                .description(req.getDescription())
                .status(TicketStatus.OPEN)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .createdBy(current)
                .build();

        Ticket saved = ticketRepository.save(ticket);
        return toDto(saved);
    }

    public List<TicketResponse> getMyTickets(Authentication auth) {
        User current = getCurrentUser(auth);
        return ticketRepository.findByCreatedBy(current)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getAssignedTickets(Authentication auth) {
        User current = getCurrentUser(auth);
        if (!isAgent(current)) {
            throw new AccessDeniedException("Only agents can see assigned tickets");
        }
        return ticketRepository.findByAssignedTo(current)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getAllTickets(Authentication auth) {
        User current = getCurrentUser(auth);
        if (!isAgent(current)) {
            throw new AccessDeniedException("Only agents can view all tickets");
        }
        return ticketRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public TicketResponse updateTicket(Long ticketId, TicketUpdateRequest req, Authentication auth) {
        User current = getCurrentUser(auth);

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        boolean isOwner = ticket.getCreatedBy().getId().equals(current.getId());
        boolean agent = isAgent(current);

        if (!isOwner && !agent) {
            throw new AccessDeniedException("Not allowed");
        }

        if (req.getSubject() != null) ticket.setSubject(req.getSubject());
        if (req.getDescription() != null) ticket.setDescription(req.getDescription());
        if (req.getStatus() != null) ticket.setStatus(req.getStatus());

        if (req.getAssignedToUserId() != null && agent) {
            User assigned = userRepository.findById(req.getAssignedToUserId())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found"));
            ticket.setAssignedTo(assigned);
        }

        ticket.setUpdatedAt(LocalDateTime.now());

        return toDto(ticketRepository.save(ticket));
    }

    private TicketResponse toDto(Ticket t) {
        return TicketResponse.builder()
                .id(t.getId())
                .subject(t.getSubject())
                .description(t.getDescription())
                .status(t.getStatus())
                .createdAt(t.getCreatedAt())
                .updatedAt(t.getUpdatedAt())
                .createdBy(t.getCreatedBy() != null ? t.getCreatedBy().getUsername() : null)
                .assignedTo(t.getAssignedTo() != null ? t.getAssignedTo().getUsername() : null)
                .build();
    }
}


