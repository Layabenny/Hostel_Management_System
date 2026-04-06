package com.example.hostel.service;

import com.example.hostel.entity.*;
import com.example.hostel.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

//@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private AdministratorRepository adminRepository;
    
    @Autowired
    private HostelRepository hostelRepository;
    
    @Autowired
    private RoomRepository roomRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private MessRepository messRepository;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Create admin if not exists
        if (!adminRepository.existsByEmail("admin@hostel.com")) {
            Administrator admin = new Administrator("Admin", "User", "9876543210", "admin@hostel.com", "admin123");
            adminRepository.save(admin);
            
            // Create hostel
            Hostel hostel = new Hostel("Boys Hostel A", admin);
            hostelRepository.save(hostel);
            
            // Create rooms
            for (int i = 1; i <= 5; i++) {
                Room room = new Room("A10" + i, hostel, 2);
                roomRepository.save(room);
            }
            
            // Create mess
            Mess mess = new Mess("Main Mess", hostel);
            messRepository.save(mess);
        }
        
        // Create student if not exists
        if (!studentRepository.existsByEmail("alice@student.com")) {
            Student student = new Student("Alice", "Johnson", "9999999901", "alice@student.com", "student123");
            student.setDept("Computer Science");
            student.setYearOfStudy("2nd Year");
            
            // Assign room
            Room room = roomRepository.findAll().get(0);
            student.setRoom(room);
            student.setHostel(room.getHostel());
            
            // Assign mess
            Mess mess = messRepository.findAll().get(0);
            student.setMess(mess);
            
            studentRepository.save(student);
            
            // Update room occupancy
            room.setOccupied(room.getOccupied() + 1);
            roomRepository.save(room);
            
            // Update hostel student count
            Hostel hostel = room.getHostel();
            hostel.setNoOfStudents(hostel.getNoOfStudents() + 1);
            hostelRepository.save(hostel);
            
            // Create payment record
            Payment payment = new Payment(5000.0, java.time.LocalDate.now(), student, "Hostel Fee");
            paymentRepository.save(payment);
        }
    }
}