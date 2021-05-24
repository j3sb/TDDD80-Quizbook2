package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class User {
    private int id;
    private String username;
    private ArrayList<Quiz> quizzes;
    private ArrayList<Like> likes;
    private ArrayList<Integer> friends;
    private ArrayList<Integer> friend_requests;
    private ArrayList<Integer> follows;

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public ArrayList<Quiz> getQuizzes() {
        return quizzes;
    }

    public ArrayList<Like> getLikes() {
        return likes;
    }

    public ArrayList<Integer> getFriends() {
        return friends;
    }

    public ArrayList<Integer> getFriend_requests() {
        return friend_requests;
    }

    public ArrayList<Integer> getFollows() {
        return follows;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", quizzes=" + quizzes +
                ", likes=" + likes +
                ", friends=" + friends +
                ", friend_request=" + friend_requests +
                ", follows=" + follows +
                '}';
    }
}
