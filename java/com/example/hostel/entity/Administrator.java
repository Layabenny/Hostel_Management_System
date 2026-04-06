package com.example.hostel.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "administrator")
public class Administrator {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "admin_id")
    private Long adminId;
    
    @Column(name = "fname", nullable = false)
    private String fname;
    
    @Column(name = "lname", nullable = false)
    private String lname;
    
    @Column(name = "mob_no", unique = true, nullable = false)
    private String mobNo;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    // Constructors
    public Administrator() {}
    
    public Administrator(String fname, String lname, String mobNo, String email, String password) {
        this.fname = fname;
        this.lname = lname;
        this.mobNo = mobNo;
        this.email = email;
        this.password = password;
    }
    
    // Getters and Setters
    public Long getAdminId() { return adminId; }
    public void setAdminId(Long adminId) { this.adminId = adminId; }
    
    public String getFname() { return fname; }
    public void setFname(String fname) { this.fname = fname; }
    
    public String getLname() { return lname; }
    public void setLname(String lname) { this.lname = lname; }
    
    public String getMobNo() { return mobNo; }
    public void setMobNo(String mobNo) { this.mobNo = mobNo; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public String getFullName() { return fname + " " + lname; }
}