package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Friends {
    private ArrayList<User> friends;

    public ArrayList<User> getFriends() {
        return friends;
    }

    @Override
    public String toString() {
        return "Friends{" +
                "friends=" + friends +
                '}';
    }
}
