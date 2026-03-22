package com.example.notification_service.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NotificationStatusEvent {

	private Long orderId;
	private String status;
}
