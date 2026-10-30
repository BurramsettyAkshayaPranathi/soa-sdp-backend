package com.klef.soa.sdp.dto;

import lombok.Data;

@Data
public class NotificationRequest
{
    private Long userId;
    private Long complaintId;
    private String message;
    private String status;
}