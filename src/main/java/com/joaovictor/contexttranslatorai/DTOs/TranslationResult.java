package com.joaovictor.contexttranslatorai.DTOs;

public record TranslationResult(
        String sourceLanguage,
        String targetLanguage,
        String translatedText,
        String summarizedText,
        String topic
) {
}