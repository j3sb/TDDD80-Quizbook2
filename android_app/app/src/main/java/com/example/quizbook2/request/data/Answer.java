package com.example.quizbook2.request.data;

public class Answer {
    private int id;
    private String answer;
    private boolean isTrue;

    @Override
    public String toString() {
        return "Answer{" +
                "id=" + id +
                ", answer='" + answer + '\'' +
                ", isTrue=" + isTrue +
                '}';
    }

    public int getId() {
        return id;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isTrue() {
        return isTrue;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public void setTrue(boolean aTrue) {
        isTrue = aTrue;
    }

}
