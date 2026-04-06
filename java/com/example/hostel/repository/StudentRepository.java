package com.example.hostel.repository;

import com.example.hostel.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Student findByEmail(String email);

    Student findByStudentId(Long studentId); // ✅ FIXED TYPE

    boolean existsByEmail(String email);

    boolean existsByMobNo(String mobNo);

    List<Student> findByHostelHostelId(Long hostelId);

    List<Student> findByRoomRoomId(Long roomId);

    List<Student> findByMessMessId(Long messId);
    
    int countByHostelHostelId(Long hostelId);
}