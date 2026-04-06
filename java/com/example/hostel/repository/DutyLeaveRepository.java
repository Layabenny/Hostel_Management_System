package com.example.hostel.repository;

import com.example.hostel.entity.DutyLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DutyLeaveRepository extends JpaRepository<DutyLeave, Long> {

    List<DutyLeave> findByStudent_StudentId(Long studentId);
   
}