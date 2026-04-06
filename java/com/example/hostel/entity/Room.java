package com.example.hostel.entity;

import javax.persistence.*;
import java.util.List;

@Entity
@Table(name = "room")
public class Room {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;
    
    @Column(name = "room_number", nullable = false)
    private String roomNumber;
    
    @ManyToOne
    @JoinColumn(name = "hostel_id", nullable = false)
    private Hostel hostel;
    
    private Integer capacity = 1;
    private Integer occupied = 0;
    
    @OneToMany(mappedBy = "room")
    private List<Student> students;
    
    @OneToMany(mappedBy = "room")
    private List<Furniture> furniture;
    
    // Constructors
    public Room() {}
    
    public Room(String roomNumber, Hostel hostel, Integer capacity) {
        this.roomNumber = roomNumber;
        this.hostel = hostel;
        this.capacity = capacity;
    }
    
    // Getters and Setters
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public Hostel getHostel() { return hostel; }
    public void setHostel(Hostel hostel) { this.hostel = hostel; }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public Integer getOccupied() { return occupied; }
    public void setOccupied(Integer occupied) { this.occupied = occupied; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
    
    public List<Furniture> getFurniture() { return furniture; }
    public void setFurniture(List<Furniture> furniture) { this.furniture = furniture; }
    
    public boolean isAvailable() { return occupied < capacity; }
}