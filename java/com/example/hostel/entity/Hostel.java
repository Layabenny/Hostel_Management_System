package com.example.hostel.entity;

import javax.persistence.*;

@Entity
@Table(name = "hostel")
public class Hostel {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hostel_id")
    private Long hostelId;
    
    @Column(name = "hostel_name", nullable = false)
    private String hostelName;
    
    @Column(name = "no_of_rooms")
    private Integer noOfRooms = 0;
    
    @Column(name = "no_of_students")
    private Integer noOfStudents = 0;
    
    @ManyToOne
    @JoinColumn(name = "admin_id")
    private Administrator administrator;
    
    private double hostelFee;
    private double messFee;
    private double cautionDeposit;
    
    // Constructors
    public Hostel() {}
    
    public Hostel(String hostelName, Administrator administrator) {
        this.hostelName = hostelName;
        this.administrator = administrator;
    }
    
    // Getters and Setters
    public Long getHostelId() { return hostelId; }
    public void setHostelId(Long hostelId) { this.hostelId = hostelId; }
    
    public String getHostelName() { return hostelName; }
    public void setHostelName(String hostelName) { this.hostelName = hostelName; }
    
    public Integer getNoOfRooms() { return noOfRooms; }
    public void setNoOfRooms(Integer noOfRooms) { this.noOfRooms = noOfRooms; }
    
    public Integer getNoOfStudents() { return noOfStudents; }
    public void setNoOfStudents(Integer noOfStudents) { this.noOfStudents = noOfStudents; }
    
    public Administrator getAdministrator() { return administrator; }
    public void setAdministrator(Administrator administrator) { this.administrator = administrator; }
    
    public double getHostelFee() {
        return hostelFee;
    }

    public void setHostelFee(double hostelFee) {
        this.hostelFee = hostelFee;
    }

    public double getMessFee() {
        return messFee;
    }

    public void setMessFee(double messFee) {
        this.messFee = messFee;
    }

    public double getCautionDeposit() {
        return cautionDeposit;
    }

    public void setCautionDeposit(double cautionDeposit) {
        this.cautionDeposit = cautionDeposit;
    }
}