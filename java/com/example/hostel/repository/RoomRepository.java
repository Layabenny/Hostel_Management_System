package com.example.hostel.repository;

import com.example.hostel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

	List<Room> findByHostelHostelId(Long hostelId);

    Room findByHostelHostelIdAndRoomNumber(Long hostelId, String roomNumber);

    // ✅ ADD THIS
    int countByHostelHostelId(Long hostelId);
}