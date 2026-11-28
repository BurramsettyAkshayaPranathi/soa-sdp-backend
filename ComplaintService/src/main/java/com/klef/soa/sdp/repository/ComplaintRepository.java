package com.klef.soa.sdp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.klef.soa.sdp.entity.Complaint;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>
{
    List<Complaint> findByUserId(Long userId);

    @Query("SELECT c FROM Complaint c ORDER BY " +
           "CASE " +
           "WHEN UPPER(c.priority) = 'HIGH' THEN 1 " +
           "WHEN UPPER(c.priority) = 'MEDIUM' THEN 2 " +
           "WHEN UPPER(c.priority) = 'LOW' THEN 3 " +
           "ELSE 4 END")
    List<Complaint> findAllOrderByPriority();
}