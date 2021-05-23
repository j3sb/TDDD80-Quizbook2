package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.example.quizbook2.R;

import java.util.ArrayList;


public class CreateQuestionFragment extends Fragment {
    int questionType;
    String question;
    ArrayList<String> answers;


    public CreateQuestionFragment(int questionType) {
        this.questionType = questionType;
    }

    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("fraglist oncreateview ------------------------------------------------------------------");
        switch (questionType) {
            case 0:
                return inflater.inflate(R.layout.create_quiz_single_answer_quest, container, false);
            case 1:
                return inflater.inflate(R.layout.create_quiz_multi_answer_quest, container, false);
            case 2:
                return inflater.inflate(R.layout.create_quiz_input_answer_quest, container, false);
            default:
                return inflater.inflate(R.layout.create_quiz_input_answer_quest, container, false);
        }
    }

    public void onViewCreated(View view,
                              Bundle savedInstanceState) {
        /*
        Button addSingle = (Button) getView().findViewById(R.id.add_question_sing);
        addSingle.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame, new CreateQuestionFragment(0)).commit();
        });

        Button addMulti = (Button) getView().findViewById(R.id.add_question_mul);
        addMulti.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame, new CreateQuestionFragment(1)).commit();
        });

        Button addInput = (Button) getView().findViewById(R.id.add_question_input);
        addInput.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().remove(this.getTargetFragment()).commit();
        });
        */
    }
}
