package com.example.sentencestructure;

import java.util.List;

public class SentenceStructureQuestion {
    private String correctSentence;
    private List<String> words;

    public SentenceStructureQuestion() {
        // Default constructor required for Firebase
    }

    public SentenceStructureQuestion(String correctSentence, List<String> words) {
        this.correctSentence = correctSentence;
        this.words = words;
    }

    public String getCorrectSentence() {
        return correctSentence;
    }

    public List<String> getWords() {
        return words;
    }

    public void setCorrectSentence(String correctSentence) {
        this.correctSentence = correctSentence;
    }

    public void setWords(List<String> words) {
        this.words = words;
    }
}
