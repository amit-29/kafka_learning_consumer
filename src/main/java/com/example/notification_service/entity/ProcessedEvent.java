package com.example.notification_service.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class ProcessedEvent {

    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String eventId;

    
}