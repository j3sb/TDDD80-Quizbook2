package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Question {
    private int id;
    private String question;

    private int questionType;

    @Override
    public String toString() {
        return "Question{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", questionType=" + questionType +
                ", answers=" + answers +
                '}';
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setQuestionType(int questionType) {
        this.questionType = questionType;
    }

    public void setAnswers(ArrayList<Answer> answers) {
        this.answers = answers;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public int getQuestionType() {
        return questionType;
    }

    public ArrayList<Answer> getAnswers() {
        return answers;
    }

    private ArrayList<Answer> answers;
}
