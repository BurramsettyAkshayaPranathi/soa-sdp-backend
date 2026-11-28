package com.klef.soa.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.soa.sdp.entity.Assignment;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long>
{
 List<Assignment> findByStatusIgnoreCase(String status);
}