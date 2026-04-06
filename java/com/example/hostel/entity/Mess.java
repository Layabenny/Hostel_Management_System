package com.example.hostel.entity;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "mess")
public class Mess {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mess_id")
    private Long messId;
    
    @Column(name = "mess_name", nullable = false)
    private String messName;
    
    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private Hostel hostel;
    
    @OneToMany(mappedBy = "mess")
    private List<Student> students;
    
    // Constructors
    public Mess() {}
    
    public Mess(String messName, Hostel hostel) {
        this.messName = messName;
        this.hostel = hostel;
    }
    
    // Getters and Setters
    public Long getMessId() { return messId; }
    public void setMessId(Long messId) { this.messId = messId; }
    
    public String getMessName() { return messName; }
    public void setMessName(String messName) { this.messName = messName; }
    
    public Hostel getHostel() { return hostel; }
    public void setHostel(Hostel hostel) { this.hostel = hostel; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
}