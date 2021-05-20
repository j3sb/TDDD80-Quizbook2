package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Users {
    ArrayList<User> users;

    @Override
    public String toString() {
        return "Users{" +
                "users=" + users +
                '}';
    }

    public ArrayList<User> getUsers() {
        return users;
    }
}
