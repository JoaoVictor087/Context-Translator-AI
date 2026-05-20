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
    public String saveTranslation(String sourceLanguage,
                                  String targetLanguage,
                                  String topic,
                                  String originalText,
                                  String translatedText,
                                  String summarizedText){
        translationHistoryService.saveTranslation(sourceLanguage, targetLanguage, topic, originalText, translatedText, summarizedText);
        return "Histórico salvo com sucesso";
    }

    @Tool(description = "Returns rules for translating technical texts, code documentation and Markdown files.")
    public TranslationRules getTechnicalTranslationRules() {
        return new TranslationRules(
                true,
                true,
                true,
                "Preserve Markdown structure, code blocks, class names, method names, commands, framework names and library names."
        );
    }

    public record TranslationRules(
            boolean preserveMarkdown,
            boolean preserveCodeBlocks,
            boolean preserveTechnicalTerms,
            String instruction
    ) {
    }
}
