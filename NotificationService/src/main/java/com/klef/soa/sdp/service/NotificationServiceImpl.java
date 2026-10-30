
package com.klef.soa.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.klef.soa.sdp.client.UserClient;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.dto.NotificationRequest;
import com.klef.soa.sdp.dto.NotificationResponse;
import com.klef.soa.sdp.entity.Notification;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.NotificationRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository repository;

    @Autowired
    private UserClient userClient;

    @Lazy
    @Autowired
    private NotificationService self;

    // ==========================================
    // ADD NOTIFICATION (NO CIRCUIT BREAKER)
    // ==========================================

    @Override
    public NotificationResponse saveNotification(
            NotificationRequest request) {

        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .complaintId(request.getComplaintId())
                .message(request.getMessage())
                .status(request.getStatus())
                .build();

        Notification savedNotification =
                repository.save(notification);

        return mapToResponse(savedNotification);
    }

    // ==========================================
    // GET USER DETAILS FROM USERSERVICE
    // ==========================================

    @Override
    public UserResponse getUserDetails(Long userId) {

        return userClient.getUserById(userId);
    }

    // ==========================================
    // GET ALL NOTIFICATIONS
    // ==========================================

    @Override
    public List<NotificationResponse> getAllNotifications() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // GET NOTIFICATIONS BY USER ID
    // CIRCUIT BREAKER ENABLED
    // ==========================================

    @Override
    @CircuitBreaker(
            name = "UserService",
            fallbackMethod = "getNotificationsFallback"
    )
    public List<NotificationResponse> getNotificationsByUser(
            Long userId) {

        // Communicate with UserService
        UserResponse user = self.getUserDetails(userId);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        // Fetch notifications from database
        return repository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ==========================================
    // CIRCUIT BREAKER FALLBACK
    // ==========================================

    public List<NotificationResponse> getNotificationsFallback(
            Long userId,
            Throwable throwable) {

        System.out.println("==========================");
        System.out.println("UserService is unavailable");
        System.out.println("Customer ID: " + userId);
        System.out.println("Error: " + throwable.getMessage());
        System.out.println("Circuit Breaker fallback executed");
        System.out.println("Returning empty notification list");
        System.out.println("==========================");

        return List.of();
    }

    // ==========================================
    // GET NOTIFICATION BY ID
    // ==========================================

    @Override
    public NotificationResponse getNotificationById(Long id) {

        Notification notification = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id : " + id));

        return mapToResponse(notification);
    }

    // ==========================================
    // UPDATE NOTIFICATION
    // ==========================================

    @Override
    public NotificationResponse updateNotification(
            Long id,
            NotificationRequest request) {

        Notification notification = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Notification not found with id : " + id));

        notification.setUserId(request.getUserId());
        notification.setComplaintId(request.getComplaintId());
        notification.setMessage(request.getMessage());
        notification.setStatus(request.getStatus());

        Notification updatedNotification =
                repository.save(notification);

        return mapToResponse(updatedNotification);
    }

    // ==========================================
    // ENTITY TO RESPONSE DTO
    // ==========================================

    private NotificationResponse mapToResponse(
            Notification notification) {

        return NotificationResponse.builder()
                .id(notification.getId())
                .userId(notification.getUserId())
                .complaintId(notification.getComplaintId())
                .message(notification.getMessage())
                .status(notification.getStatus())
                .build();
    }
}
