package com.joaovictor.contexttranslatorai.Repository;

import com.joaovictor.contexttranslatorai.Entity.TranslationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TranslationHistoryRepository extends JpaRepository<TranslationHistory, Long> {
}
