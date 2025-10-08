package com.intelligence.model;

import lombok.Data;

import java.util.List;

@Data
public class GetMeetingsResponse {

    private List<MeetingResponse> meetings;
    private Metadata metadata;
}
