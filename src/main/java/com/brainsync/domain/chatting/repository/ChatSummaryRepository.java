package com.brainsync.domain.chatting.repository;

import com.brainsync.domain.chatting.entity.ChatSummary;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatSummaryRepository extends MongoRepository<ChatSummary, String> {
}
