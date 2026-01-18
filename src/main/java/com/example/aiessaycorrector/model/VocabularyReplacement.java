package com.example.aiessaycorrector.model;

import java.io.Serializable;

public class VocabularyReplacement implements Serializable {
    private String originalWord;
    private String replacementWord;
    private String explanation;

    public VocabularyReplacement() {}

    public VocabularyReplacement(String originalWord, String replacementWord, String explanation) {
        this.originalWord = originalWord;
        this.replacementWord = replacementWord;
        this.explanation = explanation;
    }

    // Getters and Setters
    public String getOriginalWord() { return originalWord; }
    public void setOriginalWord(String originalWord) { this.originalWord = originalWord; }

    public String getReplacementWord() { return replacementWord; }
    public void setReplacementWord(String replacementWord) { this.replacementWord = replacementWord; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
