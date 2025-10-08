package com.intelligence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponse {

    private String id;
    private String title;
    private String status;
    private String fileName;
    private List<String> followUps;
    private String updatedAt;
}
