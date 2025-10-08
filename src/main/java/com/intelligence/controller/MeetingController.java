package com.intelligence.controller;

import com.intelligence.entity.Meeting;
import com.intelligence.model.*;
import com.intelligence.service.MeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingService meetingService;

    @PostMapping
    public ResponseEntity<GetMeetingsResponse> getAllMeetings(@RequestBody MeetingRequest meetingRequest) {
        var response = meetingService.getAllMeetings(meetingRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/start-upload")
    public ResponseEntity<Map<String, Object>> startUpload(@RequestParam String title, @RequestParam MultipartFile file,
                                                           @RequestParam String userId) throws IOException {
        Meeting m = meetingService.createMeeting(title, file);
        return ResponseEntity.ok(Map.of("meetingId", m.getId()));
    }

    @GetMapping("/analytics")
    public ResponseEntity<List<MeetingStatusCount>> getAnalytics() {
        var response = meetingService.getAnalytics();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/follow-ups")
    public ResponseEntity<List<MeetingFollowUps>> getFollowUps() {
        var response = meetingService.getFollowUps();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/details")
    public ResponseEntity<MeetingDetails> getMeetingDetails(@PathVariable String id) {
        var res = meetingService.getMeetingDetails(id);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{id}/preview")
    public ResponseEntity<byte[]> previewFile(@PathVariable String id) {
        Meeting meeting = meetingService.getMeetingById(id);
        if (meeting == null || meeting.getFileContent() == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = getMediaType(meeting.getFileName());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType); // or detect from fileName
        headers.setContentDisposition(ContentDisposition.inline().filename(meeting.getFileName()).build());

        return new ResponseEntity<>(meeting.getFileContent(), headers, HttpStatus.OK);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable String id) {
        Meeting meeting = meetingService.getMeetingById(id);
        if (meeting == null || meeting.getFileContent() == null) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = getMediaType(meeting.getFileName());
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(mediaType);
        headers.setContentDisposition(ContentDisposition.attachment().filename(meeting.getFileName()).build());

        return new ResponseEntity<>(meeting.getFileContent(), headers, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMeeting(@PathVariable String id) {
        boolean deleted = meetingService.deleteMeeting(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private MediaType getMediaType(String fileName) {
        if (fileName == null) return MediaType.APPLICATION_OCTET_STREAM;

        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) return MediaType.APPLICATION_PDF;
        if (lower.endsWith(".txt")) return MediaType.TEXT_PLAIN;
        if (lower.endsWith(".doc") || lower.endsWith(".docx"))
            return MediaType.parseMediaType("application/msword");

        return MediaType.APPLICATION_OCTET_STREAM;
    }
}