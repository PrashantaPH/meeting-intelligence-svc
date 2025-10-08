package com.intelligence.repository;

import com.intelligence.entity.MeetingDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MeetingDocumentRepository extends MongoRepository<MeetingDocument, String> {
    MeetingDocument findByMeetingId(String meetingId);
    boolean existsByMeetingId(String meetingId);
    void deleteByMeetingId(String meetingId);
}

