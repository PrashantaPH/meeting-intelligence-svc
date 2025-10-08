package com.intelligence.listeners;

import com.intelligence.entity.Meeting;
import com.intelligence.entity.MeetingDocument;
import com.intelligence.model.MeetingProcessEvent;
import com.intelligence.repository.MeetingDocumentRepository;
import com.intelligence.repository.MeetingRepository;
import com.intelligence.service.OpenAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;

import static com.intelligence.utils.Constants.ANALYZE_PROMPT;
import static com.intelligence.utils.Utility.convertJsonStringToEntity;
import static com.intelligence.utils.Utility.extractText;

@Slf4j
@Component
@RequiredArgsConstructor
public class MeetingEventListener {

    private final OpenAIService openAIService;
    private final MeetingRepository meetingRepository;
    private final MeetingDocumentRepository meetingDocumentRepository;

    @Async
    @EventListener
    public void handleMeetingProcessEvent(MeetingProcessEvent processEvent) throws IOException {
        log.info("Meeting ID: {}", processEvent.meetingId());

        Meeting meeting = getMeeting(processEvent.meetingId());
        meeting.setStatus("PROCESSING");
        meetingRepository.save(meeting);

        String extension = "";
        int dotIndex = meeting.getFileName().lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < meeting.getFileName().length() - 1) {
            extension = meeting.getFileName().substring(dotIndex + 1);
        }
        File tempFile = File.createTempFile("meeting-", "." + extension);
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(meeting.getFileContent());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        String text = extractText(tempFile);
//        System.out.println(text);
        MeetingDocument document = new MeetingDocument();
        if (text != null) {
            String jsonResponse = openAIService.analyzeMeeting(text, ANALYZE_PROMPT);
            document = convertJsonStringToEntity(jsonResponse, MeetingDocument.class);
            System.out.println(jsonResponse);
        } else {
            //TODO: Whisper API only for audio/video
        }
        tempFile.delete();

//        String cleaned = llmService.cleanTranscript(rawTranscript);
//        String summary = llmService.generateSummary(cleaned);
//        List<Map<String, Object>> actionItems = llmService.extractActionItems(cleaned, meetingId);
//
//        MeetingDocument doc = new MeetingDocument();
//        doc.setMeetingId(meetingId.toString());
//        doc.setTranscript(cleaned);
//        doc.setSummary(summary);
//        doc.setActionItems(actionItems);
//        doc.setFollowUps(List.of("Follow up on task review"));
        document.setMeetingId(processEvent.meetingId());
        document.setGeneratedAt(LocalDateTime.now());
        meetingDocumentRepository.save(document);

        meeting.setStatus("COMPLETED");
        meetingRepository.save(meeting);
    }

    public Meeting getMeeting(String id) {
        return meetingRepository.findById(id).orElseThrow();
    }
}
