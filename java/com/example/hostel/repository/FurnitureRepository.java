package com.example.hostel.repository;

import com.example.hostel.entity.Furniture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FurnitureRepository extends JpaRepository<Furniture, Long> {
    List<Furniture> findByRoomRoomId(Long roomId);
    List<Furniture> findByRoomHostelHostelId(Long hostelId);
  
}