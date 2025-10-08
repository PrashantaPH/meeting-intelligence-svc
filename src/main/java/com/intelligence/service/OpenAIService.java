package com.intelligence.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.File;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OpenAIService {

    private final WebClient webClient;

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.api.chat.url}")
    private String chatUrl;

    @Value("${openai.api.audio.url}")
    private String audioUrl;

    public String transcribeAudioOrVideo(File file) {
        var res = webClient.post()
                .uri(audioUrl)
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData("file", new FileSystemResource(file))
                        .with("model", "whisper-1"))
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> (String) response.get("text"))
                .block();
        System.out.println(res);
        return res;
    }

//    public String analyzeMeeting(String text, String prompt) {
//        String finalPrompt = prompt + "\n\nMeeting content:\n" + text +
//                "\n\nRespond ONLY in valid JSON with the following structure:\n" +
//                "{ \"meetingId\": \"string\", " +
//                " \"transcript\": \"string\", " +
//                " \"summary\": \"string\", " +
//                " \"actionItems\": [ {\"id\":\"string\", \"description\":\"string\", \"status\":\"string\", \"assignee\":\"string\", \"dueDate\":\"yyyy-mm-dd\"} ], " +
//                " \"followUps\": [\"string\"] }";
//
//        var res = webClient.post()
//                .uri(chatUrl)
//                .header("Authorization", "Bearer " + apiKey)
//                .header("Content-Type", "application/json")
//                .bodyValue(Map.of(
//                        "model", "gpt-4o-mini", // or gpt-4.1/gpt-4o
//                        "messages", new Object[]{
//                                Map.of("role", "system", "content", "You are a Meeting Intelligence Assistant."),
//                                Map.of("role", "user", "content", finalPrompt)
//                        }
//                ))
//                .retrieve()
//                .bodyToMono(Map.class)
//                .map(response -> {
//                    var choices = (java.util.List<Map<String, Object>>) response.get("choices");
//                    if (choices != null && !choices.isEmpty()) {
//                        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
//                        return (String) message.get("content");
//                    }
//                    return "No response from OpenAI.";
//                })
//                .block();
//        System.out.println(res);
//        return res;
//    }

//    public String analyzeMeeting(String text, String prompt) {
//        String finalPrompt = prompt + "\n\nMeeting content:\n" + text +
//                "\n\nRespond ONLY in valid JSON with the following structure:\n" +
//                "{ \"meetingId\": \"string\", " +
//                " \"transcript\": \"string\", " +
//                " \"summary\": \"string\", " +
//                " \"actionItems\": [ {\"id\":\"string\", \"description\":\"string\", \"status\":\"string\", \"assignee\":\"string\", \"dueDate\":\"yyyy-mm-dd\"} ], " +
//                " \"followUps\": [\"string\"] }";
//
//        var res = webClient.post()
//                .uri("https://openrouter.ai/api/v1/chat/completions") // ✅ OpenRouter endpoint
//                .header("Authorization", "Bearer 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") // ✅ Your OpenRouter API key
//                .header("Content-Type", "application/json")
//                .header("HTTP-Referer", "https://your-site.com") // Optional: your site URL
//                .header("X-Title", "Your Site Name") // Optional: your site name
//                .bodyValue(Map.of(
//                        "model", "openai/gpt-4o", // ✅ OpenRouter model format
//                        "messages", new Object[]{
//                                Map.of("role", "system", "content", "You are a Meeting Intelligence Assistant."),
//                                Map.of("role", "user", "content", finalPrompt)
//                        }
//                ))
//                .retrieve()
//                .bodyToMono(Map.class)
//                .map(response -> {
//                    var choices = (List<Map<String, Object>>) response.get("choices");
//                    if (choices != null && !choices.isEmpty()) {
//                        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
//                        return (String) message.get("content");
//                    }
//                    return "No response from OpenRouter.";
//                })
//                .block();
//
//        System.out.println(res);
//        return res;
//    }

//    public String analyzeMeeting(String text, String prompt) {
//        String finalPrompt = prompt + "\n\nMeeting content:\n" + text +
//                "\n\nRespond ONLY in valid JSON with the following structure:\n" +
//                "{ \"meetingId\": \"string\", " +
//                " \"transcript\": \"string\", " +
//                " \"summary\": \"string\", " +
//                " \"actionItems\": [ {\"id\":\"string\", \"description\":\"string\", \"status\":\"string\", \"assignee\":\"string\", \"dueDate\":\"yyyy-mm-dd\"} ], " +
//                " \"followUps\": [\"string\"] }";
//
//        Map<String, Object> requestBody = Map.of(
//                "model", "mistral-7b-instruct",//"openai/gpt-4o", // or use a free model like "mistralai/mistral-7b-instruct"
//                "messages", List.of(
//                        Map.of("role", "user", "content", finalPrompt)
//                )
//        );
//        try {
//            String response = webClient.post()
//                    .uri("https://openrouter.ai/api/v1/chat/completions")
//                    .header("Authorization", "Bearer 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")
//                    .header("HTTP-Referer", "https://your-site.com") // Optional
//                    .header("X-Title", "Your Site Name")             // Optional
//                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
//                    .bodyValue(requestBody)
//                    .retrieve()
//                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
//                    .map(responseMap -> {
//                        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
//                        if (choices != null && !choices.isEmpty()) {
//                            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
//                            return (String) message.get("content");
//                        }
//                        return "No response from OpenRouter.";
//                    })
//                    .block();
//
//            System.out.println(response);
//            return response;
//        } catch (WebClientResponseException e) {
//            System.err.println("Error: " + e.getStatusCode() + " - " + e.getResponseBodyAsString());
//            return "Error: " + e.getStatusCode();
//        }
//    }

    public String analyzeMeeting(String text, String prompt) {
        String finalPrompt = prompt + "\n\nMeeting content:\n" + text +
                "\n\nRespond ONLY in valid JSON with the following structure:\n" +
                "{ \"meetingId\": \"string\", " +
                " \"transcript\": \"string\", " +
                " \"summary\": \"string\", " +
                " \"actionItems\": [ {\"id\":\"string\", \"description\":\"string\", \"status\":\"string\", \"assignee\":\"string\", \"dueDate\":\"yyyy-mm-dd\"} ], " +
                " \"followUps\": [\"string\"] }";

        Client client = Client.builder()
                .apiKey("AIzaSyD32s3OCblYR7pr0BHep4bzaPm45CM0ca4") // Replace with your actual key
                .build();

        GenerateContentResponse response = client.models.generateContent(
                "gemini-2.5-flash",
                finalPrompt,
                null
        );

        System.out.println(response.text());
        return response.text();
    }


}
