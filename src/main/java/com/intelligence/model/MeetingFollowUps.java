package com.intelligence.model;

import lombok.Data;

import java.util.List;

@Data
public class MeetingFollowUps {

    private String meetingId;
    private String title;
    private List<String> followUps;
}
