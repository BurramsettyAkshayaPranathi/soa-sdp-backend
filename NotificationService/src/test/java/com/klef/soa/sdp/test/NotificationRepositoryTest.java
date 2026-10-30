package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.soa.sdp.entity.Notification;
import com.klef.soa.sdp.repository.NotificationRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class NotificationRepositoryTest
{
    @Autowired
    private NotificationRepository repository;

    @Test
    void testFindAllNotifications()
    {
        List<Notification> notifications = repository.findAll();
        assertNotNull(notifications);
        assertFalse(notifications.isEmpty());
        System.out.println("Total Notifications: " + notifications.size());
    }

    @Test
    void testFindNotificationById()
    {
        Optional<Notification> notification = repository.findById(1L);
        assertTrue(notification.isPresent());
        assertEquals(1L, notification.get().getId());
        System.out.println("Notification ID: " + notification.get().getId());
    }

    @Test
    void testDatabaseConnection()
    {
        long count = repository.count();
        assertTrue(count >= 0);
        System.out.println("Total Notifications in Database: " + count);
    }

    @Test
    void testNotificationDetails()
    {
        Optional<Notification> notification = repository.findById(1L);
        assertTrue(notification.isPresent());

        Notification foundNotification = notification.get();

        assertNotNull(foundNotification.getUserId());
        assertNotNull(foundNotification.getComplaintId());
        assertNotNull(foundNotification.getMessage());
        assertNotNull(foundNotification.getStatus());

        System.out.println("User ID: " + foundNotification.getUserId());
        System.out.println("Complaint ID: " + foundNotification.getComplaintId());
        System.out.println("Message: " + foundNotification.getMessage());
        System.out.println("Status: " + foundNotification.getStatus());
    }

    @Test
    void testTotalNotificationCount()
    {
        long count = repository.count();
        assertTrue(count >= 0);
    }
}