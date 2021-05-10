package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Quiz {
    private int id;
    private String title;
    private int author_id;
    private ArrayList<Question> questions;
    private int timestamp;
    private int likes;
    private ArrayList<Comment> comments;
}
