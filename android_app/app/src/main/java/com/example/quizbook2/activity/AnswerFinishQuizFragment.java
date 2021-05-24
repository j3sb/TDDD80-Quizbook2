package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Like;
import com.example.quizbook2.request.data.Nothing;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.User;

public class AnswerFinishQuizFragment extends Fragment {

    private int score;
    private Quiz quiz;

    private int like = 0;

    public AnswerFinishQuizFragment(int score, Quiz quiz){
            this.quiz = quiz;
            this.score = score;
        }

    @Override
    public View onCreateView(LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.answer_finish_quiz, container, false);
    }

    @Override
    public void onViewCreated (View view,
            Bundle savedInstanceState){

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());

        String token = preferences.getString("loginToken", null);


        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.get_quiz) + quiz.getId(),
                Request.Method.GET,
                Quiz.class,
                token,
                response -> this.quiz = response,
                null
        );

        if(token != null){
            // get right value for like
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                    getString(R.string.get_self),
                    Request.Method.GET,
                    User.class,
                    token,
                    response -> {
                        for (Like like: response.getLikes()) {
                            if(like.getQuiz_id() == quiz.getId()){
                                if(like.isValue()){
                                    this.like = 1;
                                }else{
                                    this.like = -1;
                                }
                                return;
                            }
                        }
                    },
                    null
            );


            Button like = (Button) getView().findViewById(R.id.like);
            like.setOnClickListener(v -> {
                like();
                StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                                getString(R.string.like_url) + quiz.getId(),
                        Request.Method.POST,
                        Nothing.class,
                        token,
                        null,
                        null
                );
            });

            Button dislike = (Button) getView().findViewById(R.id.dislike);
            dislike.setOnClickListener(v -> {
                dislike();
                StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                                getString(R.string.dislike_url) + quiz.getId(),
                        Request.Method.POST,
                        Nothing.class,
                        token,
                        null,
                        null
                );
            });

            Button comment = (Button) getView().findViewById(R.id.comment);
            comment.setOnClickListener(v ->{

            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new CommentFragment(score, quiz)).commit();

            });
        }else{


            Button like = (Button) getView().findViewById(R.id.like);
            like.setOnClickListener(v -> {
                notLoggedIn();
            });

            Button dislike = (Button) getView().findViewById(R.id.dislike);
            dislike.setOnClickListener(v -> {
                notLoggedIn();
            });

            Button comment = (Button) getView().findViewById(R.id.comment);
            comment.setOnClickListener(v ->{
                notLoggedIn();
            });
        }


        Button submit = (Button) getView().findViewById(R.id.submit);
        submit.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new MainMenuFragment()).commit();
        });


        Button retry = (Button) getView().findViewById(R.id.retry);
        retry.setOnClickListener(v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerQuizFragment(quiz)).commit();
        });

        updateText();

    }

    private void like(){
        if(like == 1){
            like = 0;
        }else{
            like = 1;
        }
        setNewLikes(quiz.getLikes() + like);
    }

    private void dislike(){
        if(like == -1){
            like = 0;
        }else{
            like = -1;
        }
        setNewLikes(quiz.getLikes() + like);
    }

    private void notLoggedIn(){
        CharSequence text = "You need to be logged in";
        int duration = Toast.LENGTH_SHORT;

        Toast toast = Toast.makeText(getContext(), getString(R.string.not_logged_in), duration);
        toast.show();
    }
    
    public void updateText(){
        TextView rightAnswers = getView().findViewById(R.id.right_answers);
        String results = "Right Answers: " + score + "/" + quiz.getQuestions().size();
        rightAnswers.setText(results);

        TextView likeCount = getView().findViewById(R.id.like_count);
        likeCount.setText(String.valueOf(quiz.getLikes()));
        
        Button comment = (Button) getView().findViewById(R.id.comment);
        comment.setText(getString(R.string.comment) + " (" + quiz.getComments().size() + ")");
    }

    private void setNewLikes(int likes){
        TextView likeCount = getView().findViewById(R.id.like_count);
        likeCount.setText(String.valueOf(likes));
    }
}
