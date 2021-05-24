package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Comment;
import com.example.quizbook2.request.data.Nothing;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

public class CommentFragment extends Fragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<Comment> listItems = new ArrayList<>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<Comment> adapter;
    private Quiz quiz;
    private int score;
    public CommentFragment(int score, Quiz quiz){
        this.score = score;
        this.quiz = quiz;
    }
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.comments, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        System.out.println(listItems);
        adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        ListView commentList = (ListView) getView().findViewById(R.id.comment_list);
        commentList.setAdapter(adapter);



        for(Comment comment: quiz.getComments()){

            SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
            String token = preferences.getString("loginToken", null);
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.get_user) + comment.getAuthor_id(),
                    Request.Method.GET,
                    User.class,
                    token,
                    response -> {
                        showComments(comment, response.getUsername());
                    },
                    null
            );

        }

    }

    public void onViewCreated (View view,
                               Bundle savedInstanceState){
        Button comment = (Button) getView().findViewById(R.id.comment_post);
        comment.setOnClickListener(v -> {
            TextView newComment = getView().findViewById(R.id.newComment);
            addComment(newComment.getText().toString());
        });

        Button back = (Button) getView().findViewById(R.id.back_comment);
        back.setOnClickListener(v -> {

            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerFinishQuizFragment(score, quiz)).commit();
        });
    }

    public void showComments(Comment comment, String author) {
        comment.setAuthor_username(author);
        listItems.add(comment);
        listItems.sort((o1, o2) -> {
            System.out.println(o1.getTimestamp() + " or " + o2.getTimestamp());
            if (o1.getTimestamp().after(o2.getTimestamp())){
                return 1;
            }else if(o1.getTimestamp().before(o2.getTimestamp())){
                return -1;
            }
            return 0;
        });

        System.out.println(listItems);
        adapter.notifyDataSetChanged();

        System.out.println(comment + "****************************************************");
    }

    public void addComment(String newComment){

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        String token = preferences.getString("loginToken", null);
        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.get_self),
                Request.Method.GET,
                User.class,
                token,
                response -> {
                    Comment comment = new Comment(0, response.getId(), newComment, new Date().toString());
                    comment.setAuthor_username(response.getUsername());
                    listItems.add(comment);
                    adapter.notifyDataSetChanged();
                    System.out.println(comment + "OOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOOO");
                },
                null
        );
        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.post_comment) + quiz.getId() + "/" + newComment,
                Request.Method.POST,
                Nothing.class,
                token,
                response -> {
                    System.out.println("Great Success");
                },
                null
        );
    }
}
