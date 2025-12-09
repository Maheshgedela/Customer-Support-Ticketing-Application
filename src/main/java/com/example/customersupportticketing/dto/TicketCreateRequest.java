package com.example.customersupportticketing.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TicketCreateRequest {

    @NotBlank
    private String subject;

    @NotBlank
    private String description;

}
