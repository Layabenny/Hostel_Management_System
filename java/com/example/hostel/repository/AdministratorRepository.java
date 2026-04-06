package com.example.hostel.repository;

import com.example.hostel.entity.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AdministratorRepository extends JpaRepository<Administrator, Long> {

    Administrator findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByMobNo(String mobNo);
}
