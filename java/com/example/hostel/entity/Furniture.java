package com.example.hostel.entity;

import javax.persistence.*;

@Entity
@Table(name = "furniture")
public class Furniture {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "furniture_id")
    private Long furnitureId;
    
    @Column(name = "furniture_type", nullable = false)
    private String furnitureType;
    
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    
    private Integer quantity = 1;
    private String status = "GOOD";
    
    // Constructors
    public Furniture() {}
    
    public Furniture(String furnitureType, Room room, Integer quantity) {
        this.furnitureType = furnitureType;
        this.room = room;
        this.quantity = quantity;
    }
    
    // Getters and Setters
    public Long getFurnitureId() { return furnitureId; }
    public void setFurnitureId(Long furnitureId) { this.furnitureId = furnitureId; }
    
    public String getFurnitureType() { return furnitureType; }
    public void setFurnitureType(String furnitureType) { this.furnitureType = furnitureType; }
    
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}