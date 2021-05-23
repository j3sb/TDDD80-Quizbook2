package com.example.quizbook2.request.data;

import java.util.Date;

public class Comment {
    private int id;
    private int author_id;
    private String author_username;
    private String comment;
    private String timestamp;

    public Comment(int id, int author_id, String comment, String timestamp) {
        this.id = id;
        this.author_id = author_id;
        this.comment = comment;
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return
                author_username + ": " + comment;
    }

    public void setAuthor_username(String author_username) {
        this.author_username = author_username;
    }

    public String getAuthor_username() {
        return author_username;
    }

    public int getId() {
        return id;
    }

    public int getAuthor_id() {
        return author_id;
    }

    public String getComment() {
        return comment;
    }

    public Date getTimestamp() {
        return TimeStampConverter.parse(timestamp);
    }
}
