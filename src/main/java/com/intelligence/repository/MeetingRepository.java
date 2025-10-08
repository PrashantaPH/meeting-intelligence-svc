package com.intelligence.repository;

import com.intelligence.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MeetingRepository extends JpaRepository<Meeting, String> {

    long countByStatus(String completed);
}
