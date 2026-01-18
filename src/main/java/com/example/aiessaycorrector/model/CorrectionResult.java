package com.example.aiessaycorrector.model;

import java.util.List;

import java.io.Serializable;
import java.util.List;

public class CorrectionResult implements Serializable {
    private List<GrammarError> grammarErrors;
    private List<String> writingSuggestions;
    private List<VocabularyReplacement> vocabularyReplacements;
    private int score;
    private String correctedContent;

    // 构造方法
    public CorrectionResult(List<GrammarError> grammarErrors,
                            List<String> writingSuggestions,
                            List<VocabularyReplacement> vocabularyReplacements,
                            int score, String correctedContent) {
        this.grammarErrors = grammarErrors;
        this.writingSuggestions = writingSuggestions;
        this.vocabularyReplacements = vocabularyReplacements;
        this.score = score;
        this.correctedContent = correctedContent;
    }

    // getter和setter方法
    public List<GrammarError> getGrammarErrors() { return grammarErrors; }
    public void setGrammarErrors(List<GrammarError> grammarErrors) { this.grammarErrors = grammarErrors; }

    public List<String> getWritingSuggestions() { return writingSuggestions; }
    public void setWritingSuggestions(List<String> writingSuggestions) { this.writingSuggestions = writingSuggestions; }

    public List<VocabularyReplacement> getVocabularyReplacements() { return vocabularyReplacements; }
    public void setVocabularyReplacements(List<VocabularyReplacement> vocabularyReplacements) { this.vocabularyReplacements = vocabularyReplacements; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getCorrectedContent() { return correctedContent; }
    public void setCorrectedContent(String correctedContent) { this.correctedContent = correctedContent; }
}