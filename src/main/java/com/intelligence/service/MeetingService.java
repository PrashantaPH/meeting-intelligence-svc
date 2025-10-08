package com.intelligence.service;

import com.intelligence.entity.Meeting;
import com.intelligence.entity.MeetingDocument;
import com.intelligence.model.*;
import com.intelligence.repository.MeetingDocumentRepository;
import com.intelligence.repository.MeetingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final MeetingDocumentRepository meetingDocumentRepository;
    private final ApplicationEventPublisher eventPublisher;

    public Meeting createMeeting(String title, MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        byte[] fileContent = file.getBytes();
        Meeting meeting = Meeting.builder()
                .title(title)
                .status("PENDING")
                .fileName(fileName)
                .fileContent(fileContent)
                .userId(null)
                .build();
        meetingRepository.save(meeting);
        eventPublisher.publishEvent(new MeetingProcessEvent(meeting.getId()));

//        File tempFile = File.createTempFile("upload-", fileName);
//        file.transferTo(tempFile);
//        String text = extractText(tempFile);
//        System.out.println(text);
//        if (text != null) {
//            String prompt = """
//                Analyze the following meeting transcript and extract:
//                - Key action items (as bullet points).
//                - Decisions made.
//                - Any follow-up tasks.
//                - Removing filler words (um, ah, you know).
//                - Correcting grammar & punctuation.
//                - Keeping speaker labels intact.
//
//                Transcript:
//                %s
//                """;
//            String jsonResponse = openAIService.analyzeMeeting(text, prompt);
////            convertJsonStringToEntity(jsonResponse, MeetingDocument.class);
//            System.out.println(jsonResponse);
//        } else {
//            //TODO: Whisper API only for audio/video
//        }
//        tempFile.delete();

//        String prompt = """
//                You are an assistant. Clean the following transcript by:
//                - Removing filler words (um, ah, you know).
//                - Correcting grammar & punctuation.
//                - Keeping speaker labels intact.
//
//                Transcript:
//                %s
//                """.formatted(fileContent.toString());
        return meeting;
    }

    public MeetingDocument getDoc(String meetingId) {
        return meetingDocumentRepository.findByMeetingId(meetingId);
    }

    public Meeting getMeetingById(String id) {
        return meetingRepository.findById(id).orElse(null);
    }

    public GetMeetingsResponse getAllMeetings(MeetingRequest meetingRequest) {
        List<Meeting> meetingList = meetingRepository.findAll();
        Iterable<MeetingDocument> meetingDocuments = meetingDocumentRepository.findAll();

        // Filter by search keyword
        if (meetingRequest.search() != null && !meetingRequest.search().isEmpty()) {
            meetingList = meetingList.stream()
                    .filter(meeting -> meeting.getTitle().toLowerCase().contains(meetingRequest.search().toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Sort
        Comparator<Meeting> comparator = getMeetingComparator(meetingRequest);
        if ("DESC".equalsIgnoreCase(meetingRequest.sortDirection())) {
            comparator = comparator.reversed();
        }
        meetingList.sort(comparator);

        Metadata metadata = getMetadata(meetingRequest, meetingList.size());
        // Pagination
        int start = (meetingRequest.pageNumber() - 1) * meetingRequest.pageSize();
        int end = Math.min(start + meetingRequest.pageSize(), meetingList.size());

        if (start >= meetingList.size()) {
            GetMeetingsResponse emptyResponse = new GetMeetingsResponse();
            emptyResponse.setMeetings(Collections.emptyList());
            emptyResponse.setMetadata(metadata);
            return emptyResponse;
        }
        List<Meeting> paginatedList = meetingList.subList(start, end);

        // Map to response
        GetMeetingsResponse response = new GetMeetingsResponse();
        List<MeetingResponse> meetingResponseList = new ArrayList<>();
        paginatedList.forEach(meeting -> {
            MeetingResponse meetingResponse = new MeetingResponse();
            meetingResponse.setId(meeting.getId());
            meetingResponse.setTitle(meeting.getTitle());
            meetingResponse.setStatus(meeting.getStatus());
            meetingResponse.setFileName(meeting.getFileName());
            meetingResponse.setUpdatedAt(meeting.getUpdatedAt().toString());

            meetingDocuments.forEach(meetingDocument -> {
                if (meeting.getId().equals(meetingDocument.getMeetingId())) {
                    meetingResponse.setFollowUps(meetingDocument.getFollowUps());
                }
            });

            meetingResponseList.add(meetingResponse);
        });

        response.setMeetings(meetingResponseList);
        response.setMetadata(metadata);
        return response;
    }

    private static Comparator<Meeting> getMeetingComparator(MeetingRequest meetingRequest) {
        Comparator<Meeting> comparator;
        switch (meetingRequest.sortBy()) {
            case "title":
                comparator = Comparator.comparing(Meeting::getTitle, Comparator.nullsLast(String::compareToIgnoreCase));
                break;
            case "status":
                comparator = Comparator.comparing(Meeting::getStatus, Comparator.nullsLast(String::compareToIgnoreCase));
                break;
            case "updatedAt":
                comparator = Comparator.comparing(Meeting::getUpdatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            default:
                comparator = Comparator.comparing(Meeting::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
        }
        return comparator;
    }

    private static Metadata getMetadata(MeetingRequest meetingRequest, int total) {
        int pageNumber = meetingRequest.pageNumber();
        int pageSize = meetingRequest.pageSize();
        int totalPages = (int) Math.ceil((double) total / pageSize);
        return new Metadata(total, pageNumber, pageSize, totalPages);
    }

    public List<MeetingStatusCount> getAnalytics() {
        List<Meeting> meetingList = meetingRepository.findAll();
        Map<String, Long> statusCounts = meetingList.stream()
                .collect(Collectors.groupingBy(Meeting::getStatus, Collectors.counting()));

        return statusCounts.entrySet().stream()
                .map(entry -> new MeetingStatusCount(entry.getKey(), entry.getValue()))
                .toList();
    }

    public List<MeetingFollowUps> getFollowUps() {
        List<Meeting> meetingList = meetingRepository.findAll();
        Iterable<MeetingDocument> meetingDocuments = meetingDocumentRepository.findAll();

        List<MeetingFollowUps> list = new ArrayList<>();
        meetingList.forEach(meeting -> {
            MeetingFollowUps meetingFollowUps = new MeetingFollowUps();
            meetingFollowUps.setMeetingId(meeting.getId());
            meetingFollowUps.setTitle(meeting.getTitle());
            meetingDocuments.forEach(meetingDocument -> {
                if (meeting.getId().equals(meetingDocument.getMeetingId())) {
                    meetingFollowUps.setFollowUps(meetingDocument.getFollowUps());
                }
            });
            list.add(meetingFollowUps);
        });
        return list;
    }

    public MeetingDetails getMeetingDetails(String meetingId) {
        MeetingDocument doc = getDoc(meetingId);
        return new MeetingDetails(doc.getTranscript(), doc.getSummary(), doc.getActionItems(), doc.getFollowUps());
    }

    public boolean deleteMeeting(String meetingId) {
        if (meetingRepository.existsById(meetingId) && meetingDocumentRepository.existsByMeetingId(meetingId)) {
            meetingRepository.deleteById(meetingId);
            meetingDocumentRepository.deleteByMeetingId(meetingId);
            return true;
        }
        return false;
    }

}