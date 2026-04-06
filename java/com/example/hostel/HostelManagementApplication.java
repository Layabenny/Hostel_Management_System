package com.example.hostel;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HostelManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(HostelManagementApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("✅ Hostel Management System Started!");
        System.out.println("🌐 Open: http://localhost:8080/login");
        System.out.println("========================================\n");
    }
}