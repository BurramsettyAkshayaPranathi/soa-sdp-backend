package com.klef.soa.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.klef.soa.sdp.dto.NotificationRequest;

@FeignClient(name = "NotificationService")
public interface NotificationClient
{
    @PostMapping("/notification/add")
    void sendNotification(
            @RequestBody NotificationRequest request);
}