package com.klef.soa.sdp.dto;

import lombok.Data;

@Data
public class ComplaintResponse {

    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String category;
    private String priority;
    private String status;
}