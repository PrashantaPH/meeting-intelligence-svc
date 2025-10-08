package com.intelligence.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class LLMService {

    /**
     * Prompt to clean raw transcript
     */
    public String cleanTranscript(String rawTranscript) {
        String prompt = """
                You are an assistant. Clean the following transcript by:
                - Removing filler words (um, ah, you know).
                - Correcting grammar & punctuation.
                - Keeping speaker labels intact.

                Transcript:
                %s
                """.formatted(rawTranscript);

        // TODO: Call Wingsurf AI LLM API with prompt
        return callLLMApi(prompt);
    }

//    /**
//     * Prompt to extract action items & decisions
//     */
//    public MeetingInsights extractInsights(Long meetingId, String cleanedTranscript) {
//        String prompt = """
//                Analyze the following meeting transcript and extract:
//                - Key action items (as bullet points).
//                - Decisions made.
//                - Any follow-up tasks.
//
//                Transcript:
//                %s
//                """.formatted(cleanedTranscript);
//
//        String llmOutput = callLLMApi(prompt);
//
//        // Parse output → For hackathon, assume JSON response or split by sections
//        MeetingInsights insights = new MeetingInsights();
//        insights.setMeetingId(meetingId);
//        insights.setCleanedTranscript(cleanedTranscript);
//        insights.setActionItems(List.of(ActionItem.builder().description("description").status("Pending").build())); // TODO: parse
//        insights.setDecisions(java.util.List.of("Decision 1", "Decision 2")); // TODO: parse
//        return insights;
//    }

    /**
     * Prompt to summarize meeting
     */
    public String generateSummary(String cleanedTranscript) {
        String prompt = """
                Provide a concise summary of the meeting with:
                - Key topics discussed
                - Highlights
                - Major outcomes
                - Next steps

                Transcript:
                %s
                """.formatted(cleanedTranscript);

        return callLLMApi(prompt);
    }

    /**
     * Prompt to generate analytics
     */
    public String generateAnalytics(String cleanedTranscript) {
        String prompt = """
                Analyze the meeting and provide:
                - Participation insight (who spoke the most/least)
                - Productivity summary
                - Suggestions for improvement

                Transcript:
                %s
                """.formatted(cleanedTranscript);

        return callLLMApi(prompt);
    }

    /**
     * Mock LLM API call – replace with Wingsurf AI SDK/REST client
     */
    private String callLLMApi(String prompt) {
        // TODO: Replace with real Wingsurf API call
        return "MOCK_RESPONSE for prompt: " + prompt.substring(0, Math.min(80, prompt.length())) + "...";
    }

    public List<Map<String, Object>> extractActionItems(String cleanedTranscript, Long meetingId) {
        String prompt = "Extract action items with ID, description, status, assignee, and dueDate: " + cleanedTranscript;
        String response = callLLMApi(prompt);

        // mock parse response → in real use JSON parsing
        List<Map<String, Object>> items = new ArrayList<>();
        Map<String, Object> sample = new HashMap<>();
        sample.put("meetingId", meetingId.toString());
        sample.put("description", "Complete project draft");
        sample.put("status", "Open");
        sample.put("assignee", null);
        sample.put("dueDate", null);
        items.add(sample);

        return items;
    }
}
