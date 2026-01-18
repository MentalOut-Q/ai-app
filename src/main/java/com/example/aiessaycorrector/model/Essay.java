package com.example.aiessaycorrector.model;

import java.io.Serializable;
import java.util.Date;

public class Essay implements Serializable {
    private Long id;
    private String title;
    private String content;
    //private Date createdAt;
    private int score;

    public String getCorrectedContent() {
        return correctedContent;
    }

    public void setCorrectedContent(String correctedContent) {
        this.correctedContent = correctedContent;
    }

    private String correctedContent;

    public Essay() {}

    public Essay(String title, String content) {
        this.title = title;
        this.content = content;
        //this.createdAt = new Date();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

//    public Date getCreatedAt() { return createdAt; }
//    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
}
