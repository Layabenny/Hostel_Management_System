package com.example.hostel.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "payment")
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;
    
    @Column(nullable = false)
    private Double amount;
    
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "payment_type")
    private String paymentType;
    
    private String status = "PAID";
    
    // Constructors
    public Payment() {}
    
    public Payment(Double amount, LocalDate paymentDate, Student student, String paymentType) {
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.student = student;
        this.paymentType = paymentType;
    }
    
    // Getters and Setters
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    
    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }
    
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
    
    public String getPaymentType() { return paymentType; }
    public void setPaymentType(String paymentType) { this.paymentType = paymentType; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}