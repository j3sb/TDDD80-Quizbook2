package com.example.quizbook2.request.data;

import java.util.ArrayList;

public class Follows {
    private ArrayList<User> follows;

    public ArrayList<User> getFollows() {
        return follows;
    }

    @Override
    public String toString() {
        return "Follows{" +
                "follows=" + follows +
                '}';
    }
}
