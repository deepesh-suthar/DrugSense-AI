package com.drugsenseai.repository;

import com.drugsenseai.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByUserIdAndCreatedAtAfter(Long userId, LocalDateTime cutoff);
}