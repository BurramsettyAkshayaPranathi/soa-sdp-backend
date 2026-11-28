package com.klef.soa.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.soa.sdp.client.UserClient;
import com.klef.soa.sdp.client.ComplaintClient;
import com.klef.soa.sdp.client.NotificationClient;

import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.dto.ComplaintResponse;
import com.klef.soa.sdp.dto.NotificationRequest;
import com.klef.soa.sdp.dto.AssignmentRequest;
import com.klef.soa.sdp.dto.AssignmentResponse;

import com.klef.soa.sdp.entity.Assignment;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.AssignmentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
@Service
public class AssignmentServiceImpl implements AssignmentService
{
    @Autowired
    private UserClient userClient;

    @Autowired
    private ComplaintClient complaintClient;

    @Autowired
    private NotificationClient notificationClient;

    @Autowired
    private AssignmentRepository repository;

    @Override
    @CircuitBreaker(
            name = "ComplaintService",
            fallbackMethod = "ComplaintServiceFallback"
    )
    
    public AssignmentResponse saveAssignment(AssignmentRequest request)
    {
        ComplaintResponse complaint =
                complaintClient.getComplaintById(request.getComplaintId());

        UserResponse user =
                userClient.getUserById(request.getAssignedTo());

        if (!"STAFF".equals(user.getRole()))
        {
            throw new IllegalArgumentException(
                    "User is not a STAFF");
        }

        if (complaint.getCategory() == null
                || user.getDepartment() == null
                || request.getDepartment() == null
                || !complaint.getCategory().trim()
                        .equalsIgnoreCase(user.getDepartment().trim())
                || !complaint.getCategory().trim()
                        .equalsIgnoreCase(request.getDepartment().trim()))
        {
            throw new IllegalArgumentException(
                    "Complaint category, staff department and assignment department must match");
        }

        Assignment assignment = Assignment.builder()
                .complaintId(complaint.getId())
                .assignedTo(request.getAssignedTo())
                .department(request.getDepartment())
                .status(request.getStatus())
                .remarks(request.getRemarks())
                .build();

        Assignment savedAssignment = repository.save(assignment);

        // Automatically create notification for the customer
        NotificationRequest notification = new NotificationRequest();

        notification.setUserId(complaint.getUserId());
        notification.setComplaintId(complaint.getId());
        notification.setMessage(
                "Your complaint #" + complaint.getId()
                + " has been assigned to " + user.getName()
                + " from " + request.getDepartment()
                + " department.");

        notification.setStatus("UNREAD");

        notificationClient.sendNotification(notification);

        return mapToResponse(savedAssignment);
    }

    public AssignmentResponse ComplaintServiceFallback(
            AssignmentRequest request,
            Throwable throwable)
    {
        System.out.println("==========================");
        System.out.println("Complaint Service is unavailable");
        System.out.println("Circuit Breaker fallback executed");
        System.out.println("==========================");

        return null;
    }
    @Override
    public List<AssignmentResponse> getAllAssignments()
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AssignmentResponse getAssignmentById(Long id)
    {
        Assignment assignment = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Assignment not found with id : " + id));

        return mapToResponse(assignment);
    }

    @Override
    public AssignmentResponse updateAssignment(
            Long id,
            AssignmentRequest request)
    {
        Assignment assignment = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Assignment not found with id : " + id));

        assignment.setComplaintId(request.getComplaintId());
        assignment.setAssignedTo(request.getAssignedTo());
        assignment.setDepartment(request.getDepartment());
        assignment.setStatus(request.getStatus());
        assignment.setRemarks(request.getRemarks());

        Assignment updatedAssignment =
                repository.save(assignment);

        return mapToResponse(updatedAssignment);
    }

    @Override
    public void deleteAssignment(Long id)
    {
        Assignment assignment = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Assignment not found with id : " + id));

        repository.delete(assignment);
    }

    private AssignmentResponse mapToResponse(Assignment assignment)
    {
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaintId())
                .assignedTo(assignment.getAssignedTo())
                .department(assignment.getDepartment())
                .status(assignment.getStatus())
                .remarks(assignment.getRemarks())
                .build();
    }
    @Override
    public List<AssignmentResponse> getPendingAssignments()
    {
        return repository.findByStatusIgnoreCase("PENDING")
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}