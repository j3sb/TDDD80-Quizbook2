package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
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
        // get token
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        token = preferences.getString("loginToken", null);

        // request list of friends and follows
        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.get_self),
                Request.Method.GET,
                User.class,
                token,
                response -> {
                    ArrayList<Integer> friendsAndFollows = response.getFriends();
                    friendsAndFollows.addAll(response.getFollows());
                    // show the quizzes of friends and follows
                    showQuizzes(friendsAndFollows);
                },
                null
        );

        return inflater.inflate(R.layout.main_menu, container, false);
    }

    public void onViewCreated (@NonNull View view,
                               Bundle savedInstanceState){
        // "plus" button, takes you to create quiz
        FloatingActionButton newQuiz = getView().findViewById(R.id.floatingActionButton);
        newQuiz.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new CreateQuizFragment()).commit();
        });
    }

    private void showQuizzes(ArrayList<Integer> followsAndFriends){
        ArrayList<Quiz> quizzes = new ArrayList<>();

        // need to use atomicInteger for some reason if you want to access them when the request comes back
        AtomicInteger doneRequest = new AtomicInteger();
        AtomicInteger requestSize = new AtomicInteger(followsAndFriends.size());

        // for each friend make a request of their quizzes
        for (int followID: followsAndFriends) {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.get_quizzes) + followID,
                    Request.Method.GET,
                    Quizzes.class,
                    token,
                    follow_response -> {
                        // add the users quizzes to the list of quizzes
                        quizzes.addAll(follow_response.getQuizzes());
                        doneRequest.getAndIncrement();

                        // if it is the last request, show the list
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
