package com.AI.repository;



import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.AI.entity.ChatHistory;

public interface ChatHistoryRepository
        extends JpaRepository<ChatHistory, Long> {

	  List<ChatHistory>
	    findTop10BySessionIdOrderByIdDesc(
	            String sessionId
	    );
}