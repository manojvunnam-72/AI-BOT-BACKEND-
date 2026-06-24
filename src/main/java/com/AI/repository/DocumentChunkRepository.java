package com.AI.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.AI.entity.DocumentChunk;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, Long> {

}