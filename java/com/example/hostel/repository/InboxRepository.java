package com.example.hostel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.hostel.entity.InboxMessage;

public interface InboxRepository extends JpaRepository<InboxMessage, Long> {
    List<InboxMessage> findAllByOrderByCreatedAtDesc();
    List<InboxMessage> findByReadStatusFalseOrderByCreatedAtDesc();
    List<InboxMessage> findByReadStatusTrueOrderByCreatedAtDesc();
}