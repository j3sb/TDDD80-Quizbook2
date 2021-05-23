package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.quizbook2.R;

import java.util.ArrayList;

public class CreateQuizFragment extends Fragment {
    String title;
    ArrayList<CreateQuestionFragment> quiz;
    public CreateQuizFragment(){

    }
    public CreateQuizFragment(String title, ArrayList<CreateQuestionFragment> quiz){
        this.title = title;
        this.quiz = quiz;
        EditText titleName = getView().findViewById(R.id.title_quiz);
        titleName.setText(title);
        TextView numberOfQuestions = getView().findViewById(R.id.number_questions);
        numberOfQuestions.setText(quiz.size());
    }
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("fraglist oncreateview ------------------------------------------------------------------");

        return inflater.inflate(R.layout.create_quiz, container, false);
    }

    public void onViewCreated (View view,
                               Bundle savedInstanceState){
        Button newSingle = (Button) getView().findViewById(R.id.single_question);
        newSingle.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame, new CreateQuestionFragment(0)).commit();
        });

        Button newMulti = (Button) getView().findViewById(R.id.multi_question);
        newMulti.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame, new CreateQuestionFragment(1)).commit();
        });

        Button newInput = (Button) getView().findViewById(R.id.input_question);
        newInput.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame, new CreateQuestionFragment(2)).commit();
        });
    }
}
