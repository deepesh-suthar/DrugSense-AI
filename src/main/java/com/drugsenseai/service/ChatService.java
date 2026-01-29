package com.drugsenseai.service;

import com.drugsenseai.dto.ChatResponseDto;
import com.drugsenseai.model.ChatMessage;
import com.drugsenseai.repository.ChatRepository;
import com.google.api.client.util.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    @Value("${google.api.key}")
    private String geminiApiKey;

    private final OCRService ocrService;
    private final GeminiService geminiService;
    private final ChatRepository chatRepository;
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    public ChatService(OCRService ocrService, GeminiService geminiService, ChatRepository chatRepository) {
        this.ocrService = ocrService;
        this.geminiService = geminiService;
        this.chatRepository = chatRepository;
    }

    /**
     * Processes a user's message, optionally with an image, gets a response from the AI,
     * and saves the interaction to the database. Includes error handling.
     */
    public ChatResponseDto process(Long userId, String message, MultipartFile image) {
        try {
            String extractedText = "";
            // Process image only if it's provided and not empty
            if (image != null && !image.isEmpty()) {
                logger.info("Processing image for user {}", userId);
                extractedText = ocrService.extractTextFromImage(image);
                message += " " + extractedText; // Append extracted text to the main message
            }

            logger.info("Generating AI response for user {}", userId);
            String aiResponse = geminiService.generateResponse(message);

            // Check if the Gemini service itself returned an error message
            if (aiResponse.startsWith("Error")) {
                logger.error("Error from Gemini API: {}", aiResponse);
                // Return a user-friendly error without saving to DB
                return new ChatResponseDto("Sorry, the AI service is currently unavailable. Please try again later.", extractedText);
            }

            // Save the successful interaction to the database
            ChatMessage chat = new ChatMessage();
            chat.setUserId(userId);
            chat.setMessage(message);
            chat.setResponse(aiResponse);
            chatRepository.save(chat);

            return new ChatResponseDto(aiResponse, extractedText);

        } catch (IOException e) {
            logger.error("Error processing uploaded file for user {}", userId, e);
            // This catches errors during file reading (e.g., corrupt image)
            return new ChatResponseDto("There was an error processing the uploaded image. Please check the file and try again.", "");
        } catch (Exception e) {
            logger.error("An unexpected error occurred for user {}", userId, e);
            // This is a general safety net for any other unforeseen errors
            return new ChatResponseDto("An unexpected server error occurred. We have been notified and are working on it.", "");
        }
    }

    /**
     * Fetches the last 24 hours of chat history for a specific user.
     */
    public List<ChatMessage> getLast24HoursHistory(Long userId) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        return chatRepository.findByUserIdAndCreatedAtAfter(userId, cutoff);
    }
}