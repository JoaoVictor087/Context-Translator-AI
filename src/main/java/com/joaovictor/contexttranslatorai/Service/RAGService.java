package com.joaovictor.contexttranslatorai.Service;

import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class RAGService {

    public List<String> retrieveRelevantChunks(String content, String question) {
        if (content == null || content.isBlank()) {
            return List.of();
        }

        if (question == null || question.isBlank()) {
            return List.of(content);
        }

        Set<String> questionWords = extractRelevantWords(question);

        return Arrays.stream(content.split("\\n\\s*\\n"))
                .map(String::trim)
                .filter(chunk -> !chunk.isBlank())
                .sorted(Comparator.comparingInt(
                        chunk -> -countMatches(chunk, questionWords)
                ))
                .limit(3)
                .toList();
    }

    private Set<String> extractRelevantWords(String text) {
        return Arrays.stream(text.toLowerCase().split("\\W+"))
                .filter(word -> word.length() > 3)
                .collect(Collectors.toSet());
    }

    private int countMatches(String chunk, Set<String> questionWords) {
        String lowerChunk = chunk.toLowerCase();

        int matches = 0;

        for (String word : questionWords) {
            if (lowerChunk.contains(word)) {
                matches++;
            }
        }

        return matches;
    }
}