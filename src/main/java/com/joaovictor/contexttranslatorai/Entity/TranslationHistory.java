package com.joaovictor.contexttranslatorai.Entity;


import com.joaovictor.contexttranslatorai.Enums.TranslationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TranslationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String sourceLanguage;
    private String targetLanguage;
    private String topic;
    @Column(columnDefinition = "TEXT")
    private String originalText;
    @Column(columnDefinition = "TEXT")
    private String translatedText;
    @Column(columnDefinition = "TEXT")
    private String summarizedText;
    @Enumerated(EnumType.STRING)
    private TranslationStatus status;
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}

