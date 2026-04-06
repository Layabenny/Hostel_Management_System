package com.example.hostel.entity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "visitors")
public class Visitor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "visitor_id")
    private Long visitorId;
    
    @Column(name = "visitor_name", nullable = false)
    private String visitorName;

    // ✅ NEW FIELD
    @Column(name = "relationship")
    private String relationship;
    
    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;
    
    @Column(name = "in_time", nullable = false)
    private LocalTime inTime;
    
    @Column(name = "out_time")
    private LocalTime outTime;
    
    private String purpose;
    
    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    // Constructors
    public Visitor() {}
    
    // OLD constructor (keep it to avoid errors)
    public Visitor(String visitorName, LocalDate visitDate, LocalTime inTime, Student student) {
        this.visitorName = visitorName;
        this.visitDate = visitDate;
        this.inTime = inTime;
        this.student = student;
    }

    // ✅ NEW constructor (with relationship)
    public Visitor(String visitorName, String relationship, LocalDate visitDate, LocalTime inTime, Student student) {
        this.visitorName = visitorName;
        this.relationship = relationship;
        this.visitDate = visitDate;
        this.inTime = inTime;
        this.student = student;
    }
    
    // Getters and Setters
    public Long getVisitorId() { return visitorId; }
    public void setVisitorId(Long visitorId) { this.visitorId = visitorId; }
    
    public String getVisitorName() { return visitorName; }
    public void setVisitorName(String visitorName) { this.visitorName = visitorName; }

    // ✅ NEW getter/setter
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    
    public LocalDate getVisitDate() { return visitDate; }
    public void setVisitDate(LocalDate visitDate) { this.visitDate = visitDate; }
    
    public LocalTime getInTime() { return inTime; }
    public void setInTime(LocalTime inTime) { this.inTime = inTime; }
    
    public LocalTime getOutTime() { return outTime; }
    public void setOutTime(LocalTime outTime) { this.outTime = outTime; }
    
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    
    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }
}