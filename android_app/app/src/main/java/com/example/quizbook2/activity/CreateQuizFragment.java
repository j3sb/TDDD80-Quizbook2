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

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Question;
import com.example.quizbook2.request.data.Quiz;
import com.google.gson.Gson;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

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
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.create_quiz, container, false);
    }
    @Override
    public void onViewCreated (@NonNull View view,
                               Bundle savedInstanceState){
        // restore title if set
        EditText titleName = getView().findViewById(R.id.title_quiz);
        if(title != null) {
            titleName.setText(title);
        }

        // show number of questions if set
        if(questions != null) {
            TextView numberOfQuestions = getView().findViewById(R.id.number_questions_text);
            numberOfQuestions.setText(String.valueOf(questions.size()));
        }

        // single right answer button
        Button newSingle = getView().findViewById(R.id.single_question);
        newSingle.setOnClickListener(v -> {
            // show single right answer question creation fragment
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(0, questions, titleName)).commit();
        });

        // multi right answer button
        Button newMulti = getView().findViewById(R.id.multi_question);
        newMulti.setOnClickListener(v -> {
            // show multi right answer question creation fragment
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(1, questions, titleName)).commit();
        });

        // input answer button
        Button newInput = getView().findViewById(R.id.input_question);
        newInput.setOnClickListener(v -> {
            // show input answer question creation fragment
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.question_frame,
                    new CreateQuestionFragment(2, questions, titleName)).commit();
        });

        // create quiz button
        Button createQuiz = getView().findViewById(R.id.submit_quiz);
        createQuiz.setOnClickListener(v -> {
            // create quiz and set data
            Quiz quiz = new Quiz();
            quiz.setQuestions(questions);
            quiz.setTitle(title);

            Gson gson = new Gson();

            // get token
            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
            String token = preferences.getString("loginToken", null);

            try {
                // convert quiz to Json format using gson and parsed by JSONObject
                JSONObject jsonData = new JSONObject(gson.toJson(quiz));

                // always creates an error because the server doesn't send back json but a string
                // send Json post request
                JsonObjectRequest JsonRequest = new JsonObjectRequest(Request.Method.POST,
                        getString(R.string.server_url) + getString(R.string.create_quiz),
                        jsonData,
                        response -> {
                            // show self when the quiz has been created
                            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(true,-1)).commit();
                        },
                        error -> {
                            error.printStackTrace();

                            // show self when the quiz has been created
                            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(true,-1)).commit();
                        }

                ) {
                    // set headers
                    @Override
                    public Map<String, String> getHeaders() {
                        Map<String, String> params = new HashMap<>();
                        params.put("Authorization", "Bearer " + token);

                        return params;
                    }
                };

                // add to queue
                StandartRequest.getInstance(getContext()).addToRequestQueue(JsonRequest);


            } catch (JSONException e) {
                e.printStackTrace();
            }
           });
    }
}