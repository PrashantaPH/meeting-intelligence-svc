package com.intelligence.model;

import java.util.List;
import java.util.Map;

public record MeetingDetails(
        String cleanedTranscript,
        String summary,
        List<Map<String, Object>> actionItems,
        List<String> followUps) {
}
