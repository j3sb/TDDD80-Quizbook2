package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Question;
import com.example.quizbook2.request.data.Quiz;
import com.google.gson.Gson;

import java.util.ArrayList;

public class CreateQuizFragment extends Fragment {
    private String title;
    private ArrayList<Question> questions;
    public CreateQuizFragment(){
        //TextView numberOfQuestions = getView().findViewById(R.id.number_questions);
        //numberOfQuestions.setText(0);
    }
    public CreateQuizFragment(String title, ArrayList<Question> questions){
        this.title = title;
        this.questions = questions;

    }
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("fraglist oncreateview ------------------------------------------------------------------");

        return inflater.inflate(R.layout.create_quiz, container, false);
    }
    @Override
    public void onViewCreated (View view,
                               Bundle savedInstanceState){
        if(title != null) {
            EditText titleName = getView().findViewById(R.id.title_quiz);
            titleName.setText(title);
        }
        if(questions != null) {
            TextView numberOfQuestions = getView().findViewById(R.id.number_questions_text);
            numberOfQuestions.setText(String.valueOf(questions.size()));
        }
        Button newSingle = (Button) getView().findViewById(R.id.single_question);
        newSingle.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(0, questions, title)).commit();
        });

        Button newMulti = (Button) getView().findViewById(R.id.multi_question);
        newMulti.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(1, questions, title)).commit();
        });

        Button newInput = (Button) getView().findViewById(R.id.input_question);
        newInput.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(2, questions, title)).commit();
        });
        Button createQuiz = (Button) getView().findViewById(R.id.submit_quiz);
        createQuiz.setOnClickListener(v -> {
            Quiz quiz = new Quiz();
            quiz.setQuestions(questions);
            quiz.setTitle(title);
            Gson gson = new Gson();
            System.out.println(gson.toJson(quiz)+"vvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvvv");




            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
            String token = preferences.getString("loginToken", null);
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.create_quiz),
                    Request.Method.POST,
                    Quiz.class,
                    token,
                    response -> {
                        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                        fragmentManager.beginTransaction().replace(R.id.content_frame,
                                new MainMenuFragment()).commit();
                    },
                    null
            );

        });
    }

}