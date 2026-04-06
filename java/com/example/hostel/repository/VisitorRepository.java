package com.example.hostel.repository;

import com.example.hostel.entity.Visitor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface VisitorRepository extends JpaRepository<Visitor, Long> {
    List<Visitor> findByStudentStudentId(Long studentId);
    List<Visitor> findByVisitDate(LocalDate date);
    List<Visitor> findByStudentStudentIdAndVisitDate(Long studentId, LocalDate date);
}