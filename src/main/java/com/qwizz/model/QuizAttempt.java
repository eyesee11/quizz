package com.qwizz.model;

import java.time.LocalDateTime;

public class QuizAttempt {
    private Long id;
    private Long userId;
    private Long quizId;
    private int score;
    private int totalQuestions;
    private int correctAnswers;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean completed;
    private String status; // STARTED, COMPLETED, ABANDONED

    // Constructors
    public QuizAttempt() {
    }

    public QuizAttempt(Long userId, Long quizId, int totalQuestions) {
        this.userId = userId;
        this.quizId = quizId;
        this.totalQuestions = totalQuestions;
        this.score = 0;
        this.correctAnswers = 0;
        this.startTime = LocalDateTime.now();
        this.completed = false;
        this.status = "STARTED";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public void setQuizId(Long quizId) {
        this.quizId = quizId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getPercentage() {
        if (totalQuestions == 0)
            return 0.0;
        return (double) correctAnswers / totalQuestions * 100;
    }

    @Override
    public String toString() {
        return "QuizAttempt{" +
                "id=" + id +
                ", userId=" + userId +
                ", quizId=" + quizId +
                ", score=" + score +
                ", correctAnswers=" + correctAnswers +
                ", totalQuestions=" + totalQuestions +
                ", completed=" + completed +
                ", status='" + status + '\'' +
                '}';
    }
}
