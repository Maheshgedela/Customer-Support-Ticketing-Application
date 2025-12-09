package com.example.customersupportticketing.repository;

import com.example.customersupportticketing.entity.Ticket;
import com.example.customersupportticketing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket,Long > {
    List<Ticket> findByCreatedBy(User user);
    List<Ticket> findByAssignedTo(User user);
}
