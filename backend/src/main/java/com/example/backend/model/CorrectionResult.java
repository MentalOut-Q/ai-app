package com.example.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CorrectionResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // 关键：指定自增策略
    private Long id;
    private List<GrammarError> grammarErrors;
    private List<String> writingSuggestions;
    private List<VocabularyReplacement> vocabularyReplacements;
    private String correctedContent;
    private int score;
}
