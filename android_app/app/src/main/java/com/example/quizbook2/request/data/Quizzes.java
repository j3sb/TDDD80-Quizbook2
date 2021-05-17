package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Quizzes {
    private ArrayList<Quiz> quizzes;

    @Override
    public String toString() {
        return "Quizzes{" +
                "quizzes=" + quizzes +
                '}';
    }

    public ArrayList<Quiz> getQuizzes() {
        return quizzes;
    }
}
