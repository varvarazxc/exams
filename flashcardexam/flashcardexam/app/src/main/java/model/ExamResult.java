package com.example.flashcardexam.model;

import java.util.Date;
import java.util.List;

public class ExamResult {
    private String id;
    private String userId;
    private String category;
    private int correctCount;
    private int totalCount;
    private List<String> wrongQuestions;
    private Date date;

    public ExamResult() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getCorrectCount() { return correctCount; }
    public void setCorrectCount(int correctCount) { this.correctCount = correctCount; }
    public int getTotalCount() { return totalCount; }
    public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
    public List<String> getWrongQuestions() { return wrongQuestions; }
    public void setWrongQuestions(List<String> wrongQuestions) { this.wrongQuestions = wrongQuestions; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
}