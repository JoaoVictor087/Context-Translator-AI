package com.joaovictor.contexttranslatorai.Tools;


import com.joaovictor.contexttranslatorai.Service.TranslationHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TranslationTools {
    private final TranslationHistoryService translationHistoryService;

    @Tool(description = "Saves a completed translation to the database.")
    public String saveTranslation(String fileName,
                                  String sourceLanguage,
                                  String targetLanguage,
                                  String topic,
                                  String originalText,
                                  String translatedText,
                                  String summarizedText){
        translationHistoryService.saveTranslation(fileName, sourceLanguage, targetLanguage, topic, originalText, translatedText, summarizedText);
        return "Histórico salvo com sucesso";
    }
}
