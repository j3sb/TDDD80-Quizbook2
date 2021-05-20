package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.fragment.app.Fragment;

import com.example.quizbook2.R;
import com.example.quizbook2.request.data.Comment;
import com.example.quizbook2.request.data.Quiz;

import java.util.ArrayList;
import java.util.List;

public class CommentFragment extends Fragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<String> listItems = new ArrayList<String>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;
    private Quiz quiz;
    public CommentFragment(Quiz quiz){
        this.quiz = quiz;
    }
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("fraglist oncreateview ------------------------------------------------------------------");

        return inflater.inflate(R.layout.quiz_list, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);


        for(Comment comment: quiz.getComments()){
            showComments(quiz.getTitle());
        }

        System.out.println(listItems);
        adapter = new ArrayAdapter<String>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        //setListAdapter(adapter);
        adapter.notifyDataSetChanged();


    }
    public void showComments(String quizTitle) {

        listItems.add(quizTitle);
    }
}
