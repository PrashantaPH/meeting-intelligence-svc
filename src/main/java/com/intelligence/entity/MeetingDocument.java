package com.intelligence.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "meeting_docs")
public class MeetingDocument {

    @Id
    private String id;
    private String meetingId; // use meetingId as string
    private String transcript;
    private String summary;
    private List<Map<String, Object>> actionItems; // [{id, description, status, assignee, dueDate}]
    private List<String> followUps;
    private LocalDateTime generatedAt;
}