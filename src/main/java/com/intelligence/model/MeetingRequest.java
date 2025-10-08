package com.intelligence.model;

public record MeetingRequest(
        int pageNumber,
        int pageSize,
        String sortBy,
        String sortDirection,
        String search) {}
