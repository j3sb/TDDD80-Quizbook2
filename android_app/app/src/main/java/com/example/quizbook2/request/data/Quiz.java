package com.example.quizbook2.request.data;

import java.util.ArrayList;
import java.util.Date;

public class Quiz {
    private int id;
    private String title;
    private int author_id;
    private ArrayList<Question> questions;
    private String timestamp;
    private int likes;
    private ArrayList<Comment> comments;

    @Override
    public String toString() {
        return "Quiz{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", author_id=" + author_id +
                ", questions=" + questions +
                ", timestamp=" + timestamp +
                ", likes=" + likes +
                ", comments=" + comments +
                '}';
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setQuestions(ArrayList<Question> questions) {
        this.questions = questions;
    }


    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getAuthor_id() {
        return author_id;
    }

    public ArrayList<Question> getQuestions() {
        return questions;
    }

    public Date getTimestamp() {
        return TimeStampConverter.parse(timestamp);
    }

    public int getLikes() {
        return likes;
    }

    public ArrayList<Comment> getComments() {
        return comments;
    }
}
