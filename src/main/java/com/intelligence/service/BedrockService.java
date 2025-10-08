package com.intelligence.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BedrockService {

    private String callLLM(String prompt) {
        // Simulated LLM response (replace with actual API call)
        return "[LLM Response]\n" + prompt.substring(0, Math.min(100, prompt.length())) + "...";
    }

    public String cleanTranscript(String transcript) {
        // Fallback cleaning logic
        String cleaned = transcript.replaceAll("rimember", "remember").replaceAll("amp", "and");

        // Prompt for LLM
        String prompt = """
            You are a transcription post-processor.
            Input: A raw meeting transcript with speaker labels.

            Task:
            - Correct obvious transcription errors (typos, mis-heard words).
            - Preserve speaker labels and timestamps.
            - Do NOT summarize or remove details.
            - Keep the text conversational but readable.

            Transcript:
            ---
            %s
            ---
            """.formatted(transcript);

        return cleaned + "\n\n" + callLLM(prompt);
    }

    public String generateSummary(String cleanedTranscript) {
        String prompt = """
            You are a meeting summarization assistant.

            Input: A transcript of a business meeting.

            Task:
            - Write a concise executive summary (3-5 sentences).
            - Provide bullet-point highlights (key discussion points).
            - Link highlights to agenda items if possible.
            - Keep professional and neutral tone.

            Transcript:
            ---
            %s
            ---
            """.formatted(cleanedTranscript);

        return "Summary of the meeting discussing budget and vendor decisions.\n" + callLLM(prompt);
    }

    public List<String> extractActionItems(String cleanedTranscript) {
        List<String> items = new ArrayList<>();
        String[] lines = cleanedTranscript.split("\n");
        for (String line : lines) {
            if (line.contains("ACTION:")) {
                items.add(line.split("ACTION:")[1].trim());
            }
        }

        String prompt = """
            You are an AI assistant that extracts action items and decisions from meeting transcripts.

            Input: A transcript of a meeting with multiple speakers.

            Task:
            - Identify all ACTION ITEMS: tasks that someone must complete.
            - Extract OWNER (if mentioned) and DUE DATE (if mentioned).
            - Output in JSON format.

            Transcript:
            ---
            %s
            ---
            """.formatted(cleanedTranscript);

        items.add(callLLM(prompt));
        return items;
    }

    public List<String> extractDecisions(String cleanedTranscript) {
        List<String> decisions = new ArrayList<>();
        String[] lines = cleanedTranscript.split("\n");
        for (String line : lines) {
            if (line.contains("DECISION:")) {
                decisions.add(line.split("DECISION:")[1].trim());
            }
        }

        String prompt = """
            You are an AI assistant that extracts decisions from meeting transcripts.

            Input: A transcript of a meeting with multiple speakers.

            Task:
            - Identify all DECISIONS made during the meeting.
            - Output in JSON format.

            Transcript:
            ---
            %s
            ---
            """.formatted(cleanedTranscript);

        decisions.add(callLLM(prompt));
        return decisions;
    }
}
