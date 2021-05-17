package com.example.quizbook2.request.data;

import java.util.Date;

public class Comment {
    private int id;
    private int author_id;
    private String comment;
    private String timestamp;

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", author_id=" + author_id +
                ", comment='" + comment + '\'' +
                '}';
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
