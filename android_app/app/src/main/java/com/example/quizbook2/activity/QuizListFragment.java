package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.ListFragment;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.Quizzes;
import com.example.quizbook2.request.data.User;

import java.util.ArrayList;
import java.util.List;

public class QuizListFragment extends ListFragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<String> listItems = new ArrayList<String>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;
    ArrayList<Quiz> listQuiz;

    private ArrayList<Quiz> quizzes;

    public QuizListFragment(ArrayList<Quiz> quizzes){
        this.quizzes = quizzes;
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


        for(Quiz quiz: quizzes){
            addQuiz(quiz.getTitle());
        }

        System.out.println(listItems);
        adapter = new ArrayAdapter<String>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);
        adapter.notifyDataSetChanged();


    }

    @Override
    public void onListItemClick(ListView l, View v, int position, long id){
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerQuizFragment(quizzes.get(position))).commit();
    }

    public void addQuiz(String quizTitle) {

        listItems.add(quizTitle);
    }
}
