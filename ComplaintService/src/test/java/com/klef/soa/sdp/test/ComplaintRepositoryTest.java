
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

import com.klef.soa.sdp.entity.Complaint;
import com.klef.soa.sdp.repository.ComplaintRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class ComplaintRepositoryTest
{
    @Autowired
    private ComplaintRepository repository;

    @Test
    void testFindAllComplaints()
    {
        List<Complaint> complaints = repository.findAll();
        assertNotNull(complaints);
        assertFalse(complaints.isEmpty());
        System.out.println("Total Complaints: " + complaints.size());
    }

    @Test
    void testFindComplaintById()
    {
        Optional<Complaint> complaint = repository.findById(1L);
        assertTrue(complaint.isPresent());
        assertEquals(1L, complaint.get().getId());
        System.out.println("Complaint ID: " + complaint.get().getId());
    }

    @Test
    void testDatabaseConnection()
    {
        long count = repository.count();
        assertTrue(count >= 0);
        System.out.println("Total Complaints in Database: " + count);
    }

    @Test
    void testComplaintDetails()
    {
        Optional<Complaint> complaint = repository.findById(1L);
        assertTrue(complaint.isPresent());

        Complaint foundComplaint = complaint.get();

        assertNotNull(foundComplaint.getUserId());
        assertNotNull(foundComplaint.getTitle());
        assertNotNull(foundComplaint.getDescription());
        assertNotNull(foundComplaint.getCategory());
        assertNotNull(foundComplaint.getPriority());
        assertNotNull(foundComplaint.getStatus());

        System.out.println("Title: " + foundComplaint.getTitle());
        System.out.println("Category: " + foundComplaint.getCategory());
        System.out.println("Status: " + foundComplaint.getStatus());
    }

    @Test
    void testTotalComplaintCount()
    {
        long count = repository.count();
        assertTrue(count >= 0);
    }
}
