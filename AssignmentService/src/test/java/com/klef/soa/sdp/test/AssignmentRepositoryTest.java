package com.klef.soa.sdp.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import  java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.klef.soa.sdp.entity.Assignment;
import com.klef.soa.sdp.repository.AssignmentRepository;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class AssignmentRepositoryTest
{
    @Autowired
    private AssignmentRepository repository;

    @Test
    void testFindAllAssignments()
    {
        List<Assignment> assignments = repository.findAll();
        assertNotNull(assignments);
        assertFalse(assignments.isEmpty());
        System.out.println("Total Assignments: " + assignments.size());
    }

    @Test
    void testFindAssignmentById()
    {
        Optional<Assignment> assignment = repository.findById(1L);
        assertTrue(assignment.isPresent());
        assertEquals(1L, assignment.get().getId());
        System.out.println("Assignment ID: " + assignment.get().getId());
    }

    @Test
    void testDatabaseConnection()
    {
        long count = repository.count();
        assertTrue(count >= 0);
        System.out.println("Total Assignments in Database: " + count);
    }

    @Test
    void testAssignmentDetails()
    {
        Optional<Assignment> assignment = repository.findById(1L);
        assertTrue(assignment.isPresent());

        Assignment foundAssignment = assignment.get();

        assertNotNull(foundAssignment.getComplaintId());
        assertNotNull(foundAssignment.getAssignedTo());
        assertNotNull(foundAssignment.getDepartment());
        assertNotNull(foundAssignment.getStatus());

        System.out.println("Complaint ID: " + foundAssignment.getComplaintId());
        System.out.println("Assigned To: " + foundAssignment.getAssignedTo());
        System.out.println("Department: " + foundAssignment.getDepartment());
        System.out.println("Status: " + foundAssignment.getStatus());
    }

    @Test
    void testTotalAssignmentCount()
    {
        long count = repository.count();
        assertTrue(count >= 0);
    }
}