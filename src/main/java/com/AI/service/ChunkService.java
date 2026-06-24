package com.AI.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ChunkService {

    public List<String> chunkText(
            String text,
            int chunkSize) {

        List<String> chunks =
                new ArrayList<>();

        for (int i = 0;
             i < text.length();
             i += chunkSize) {

            chunks.add(
                    text.substring(
                            i,
                            Math.min(
                                    text.length(),
                                    i + chunkSize
                            )
                    )
            );
        }

        return chunks;
    }
}