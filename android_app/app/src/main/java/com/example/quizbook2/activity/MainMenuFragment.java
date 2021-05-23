package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.Quizzes;
import com.example.quizbook2.request.data.User;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class MainMenuFragment extends Fragment {

    private String token;

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        // get quizzes
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        token = preferences.getString("loginToken", null);


        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.get_self),
                Request.Method.GET,
                User.class,
                token,
                response -> {
                    System.out.println("got quiz " + response.getFollows());
                    System.out.println("got quiz " + response.getFriends());
                    ArrayList<Integer> friendsAndFollows = response.getFriends();
                    friendsAndFollows.addAll(response.getFollows());
                    showQuizzes(friendsAndFollows);
                },
                null
        );

        System.out.println("onCreateview main");
        return inflater.inflate(R.layout.main_menu, container, false);
    }
    //floatingActionButton
    public void onViewCreated (View view,
                               Bundle savedInstanceState){
        FloatingActionButton newQuiz = (FloatingActionButton) getView().findViewById(R.id.floatingActionButton);
        newQuiz.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new CreateQuizFragment()).commit();
        });
    }
    private void showQuizzes(ArrayList<Integer> followsAndFriends){

        System.out.println("follows and friends: " + followsAndFriends);

        ArrayList<Quiz> quizzes = new ArrayList<>();
        
        AtomicInteger doneRequest = new AtomicInteger();
        AtomicInteger requestSize = new AtomicInteger(followsAndFriends.size());
        for (int followID: followsAndFriends) {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.get_quizzes) + followID,
                    Request.Method.GET,
                    Quizzes.class,
                    token,
                    follow_response -> {
                        quizzes.addAll(follow_response.getQuizzes());
                        doneRequest.getAndIncrement();
                        // show quizzes
                        System.out.println(doneRequest.get());
                        System.out.println("size " + requestSize.get());
                        if (doneRequest.get() == requestSize.get()) {
                            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                            fragmentManager.beginTransaction().replace(R.id.quiz_list, new QuizListFragment(quizzes)).commit();
                        }

                    },
                    null
            );
        }
    }
}
