package com.example.notification_service.service;


import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.notification_service.dto.NotificationStatusEvent;
import com.example.notification_service.dto.OrderCreatedEvent;
import com.example.notification_service.entity.ProcessedEvent;
import com.example.notification_service.repository.ProcessedEventRepository;


@Service
public class NotificationConsumer {

    private final ProcessedEventRepository repository;
    
    private final KafkaTemplate<String,
    NotificationStatusEvent> kafkaTemplate;


    public NotificationConsumer(ProcessedEventRepository repository,KafkaTemplate<String,
    		NotificationStatusEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate=kafkaTemplate;
    }

    @KafkaListener(
            topics = "order-created",
            groupId = "notification-group"
    )
    
    @Transactional
    public void consume(OrderCreatedEvent event) {

    	NotificationStatusEvent notificationEvent=new NotificationStatusEvent();
        // Step 1: duplicate protection
        if (repository.existsByEventId(event.getEventId())) {

            System.out.println("Duplicate event ignored");
            notificationEvent.setOrderId(event.getOrderId());
            notificationEvent.setStatus("Duplicate");

            kafkaTemplate.send("notification-status", event.getEventId(), notificationEvent);
            return;
        }

        // Step 2: process event
        System.out.println(
                "Processing order: "
                        + event.getOrderId()
        );

        // Step 3: simulate failure
        if (Math.random() < 0.3) {
        	
        	notificationEvent.setOrderId(event.getOrderId());
            notificationEvent.setStatus("Failure");

            kafkaTemplate.send("notification-status", event.getEventId(), notificationEvent);


            throw new RuntimeException("Random failure");
        }

        // Step 4: save processed event

        ProcessedEvent processedEvent =
                new ProcessedEvent();

        processedEvent.setEventId(
                event.getEventId()
        );

        repository.save(processedEvent);
        
        notificationEvent.setOrderId(event.getOrderId());
        notificationEvent.setStatus("success");

        kafkaTemplate.send("notification-status", event.getEventId(), notificationEvent);
    }
}