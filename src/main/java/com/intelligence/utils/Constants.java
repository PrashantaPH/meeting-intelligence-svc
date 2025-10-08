package com.intelligence.utils;

public class Constants {

    private Constants() {}

    public static String ANALYZE_PROMPT = """
                    Analyze the following meeting transcript and extract:
                    - Key action items (as bullet points).
                    - Decisions made.
                    - Any follow-up tasks.
                    - Removing filler words (um, ah, you know).
                    - Correcting grammar & punctuation.
                    - Keeping speaker labels intact.

                    Transcript:
                    %s
                    """;
}
