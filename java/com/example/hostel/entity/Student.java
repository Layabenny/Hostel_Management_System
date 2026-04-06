package com.example.hostel.entity;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "student")
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;
    
    @Column(nullable = false)
    private String fname;
    
    @Column(nullable = false)
    private String lname;
    
    @Column(name = "mob_no", unique = true, nullable = false)
    private String mobNo;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    private String gender;

    @Column(nullable = false)
    private String password;
    
    private String dept;
    
    @Column(name = "year_of_study")
    private String yearOfStudy;
    
    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room;
    
    @ManyToOne
    @JoinColumn(name = "hostel_id")
    private Hostel hostel;
    
    @ManyToOne
    @JoinColumn(name = "mess_id")
    private Mess mess;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @OneToMany(mappedBy = "student")
    private List<Visitor> visitors;
    
    @OneToMany(mappedBy = "student")
    private List<Payment> payments;
    
    // Constructors
    public Student() {}
    
    public Student(String fname, String lname, String mobNo, String email, String password) {
        this.fname = fname;
        this.lname = lname;
        this.mobNo = mobNo;
        this.email = email;
        this.password = password;
    }
    
    // Getters and Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    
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
    
    public String getDept() { return dept; }
    public void setDept(String dept) { this.dept = dept; }
    
    public String getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(String yearOfStudy) { this.yearOfStudy = yearOfStudy; }
    
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    
    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public Hostel getHostel() { return hostel; }
    public void setHostel(Hostel hostel) { this.hostel = hostel; }
    
    public Mess getMess() { return mess; }
    public void setMess(Mess mess) { this.mess = mess; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public List<Visitor> getVisitors() { return visitors; }
    public void setVisitors(List<Visitor> visitors) { this.visitors = visitors; }
    
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
    
    public String getFullName() { return fname + " " + lname; }
}