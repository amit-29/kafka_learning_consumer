package com.example.notification_service.dto;

import lombok.Data;

@Data
public class OrderCreatedEvent {

    private String eventId;
    private Long orderId;
    private Long userId;
    private Double amount;

}