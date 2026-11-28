package com.klef.soa.sdp.service;

import java.util.List;

import com.klef.soa.sdp.dto.NotificationRequest;
import com.klef.soa.sdp.dto.NotificationResponse;
import com.klef.soa.sdp.dto.UserResponse;

public interface NotificationService {

    NotificationResponse saveNotification(NotificationRequest request);

    List<NotificationResponse> getAllNotifications();

    NotificationResponse getNotificationById(Long id);

    NotificationResponse updateNotification(
            Long id, NotificationRequest request);

    UserResponse getUserDetails(Long userId);

    List<NotificationResponse> getNotificationsByUser(Long userId);
    
    List<NotificationResponse> getUnreadNotifications();
}