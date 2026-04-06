package com.example.hostel.repository;

import com.example.hostel.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByStudentStudentId(Long studentId);
    List<Payment> findByStudentStudentIdOrderByPaymentDateDesc(Long studentId);
    
    @Query("SELECT p FROM Payment p WHERE p.student.studentId = :studentId AND p.status = 'PAID'")
    List<Payment> findPaidPaymentsByStudent(@Param("studentId") Long studentId);
    
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.student.studentId = :studentId")
    Double getTotalPaidByStudent(@Param("studentId") Long studentId);
    
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate")
    List<Payment> findPaymentsBetweenDates(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}