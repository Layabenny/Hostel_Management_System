package com.example.hostel.service;

import com.example.hostel.repository.*;
import com.example.hostel.entity.Hostel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HostelService {

    @Autowired
    private HostelRepository hostelRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private StudentRepository studentRepository;

    public void updateCounts(Long hostelId) {

        Hostel hostel = hostelRepository.findById(hostelId).orElse(null);

        if (hostel != null) {

            int roomCount = roomRepository.countByHostelHostelId(hostelId);
            int studentCount = studentRepository.countByHostelHostelId(hostelId);

            hostel.setNoOfRooms(roomCount);
            hostel.setNoOfStudents(studentCount);

            hostelRepository.save(hostel);
        }
    }
}