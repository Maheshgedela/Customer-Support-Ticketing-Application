package com.example.customersupportticketing.dto;


import com.example.customersupportticketing.entity.TicketStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class TicketUpdateRequest {

    private String subject;
    private String description;
    private TicketStatus status;
    private Long assignedToUserId;

}
