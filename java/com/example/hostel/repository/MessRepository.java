package com.example.hostel.repository;

import com.example.hostel.entity.Mess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessRepository extends JpaRepository<Mess, Long> {
    List<Mess> findByHostelHostelId(Long hostelId);
}