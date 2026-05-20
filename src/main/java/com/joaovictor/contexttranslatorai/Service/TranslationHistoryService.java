package com.joaovictor.contexttranslatorai.Service;

import com.joaovictor.contexttranslatorai.Entity.TranslationHistory;
import com.joaovictor.contexttranslatorai.Enums.TranslationStatus;
import com.joaovictor.contexttranslatorai.Repository.TranslationHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TranslationHistoryService {
    private TranslationHistoryRepository repository;

    public TranslationHistory saveTranslation(String fileName,
                                              String sourceLanguage,
                                              String targetLanguage,
                                              String topic,
                                              String originalText,
                                              String translatedText,
                                              String summarizedText) {

        TranslationHistory history = TranslationHistory.builder()
                .fileName(fileName)
                .sourceLanguage(sourceLanguage)
                .targetLanguage(targetLanguage)
                .topic(topic)
                .originalText(originalText)
                .translatedText(translatedText)
                .summarizedText(summarizedText)
                .status(TranslationStatus.COMPLETED)
                .build();

        repository.save(history);
        return history;
    }
}
