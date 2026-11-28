package com.klef.soa.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.sdp.entity.Notification;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // Find notifications using customer user ID
    List<Notification> findByUserId(Long userId);
    List<Notification> findByStatusIgnoreCase(String status);
}