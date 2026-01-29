package com.drugsenseai.dto;

public class ChatResponseDto {
    private String aiResponse;
    private String extractedText;

    // --- Manually Added Constructors ---

    public ChatResponseDto() {
        // No-argument constructor
    }

    public ChatResponseDto(String aiResponse, String extractedText) {
        this.aiResponse = aiResponse;
        this.extractedText = extractedText;
    }

    // --- Manually Added Getters and Setters ---

    public String getAiResponse() {
        return aiResponse;
    }

    public void setAiResponse(String aiResponse) {
        this.aiResponse = aiResponse;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }
}