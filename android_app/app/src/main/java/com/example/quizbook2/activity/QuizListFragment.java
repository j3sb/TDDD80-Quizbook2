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
    private List<Quiz> listItems = new ArrayList<>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    private ArrayAdapter<Quiz> adapter;
    private ArrayList<Quiz> listQuiz;

    private ArrayList<Quiz> quizzes;

    public QuizListFragment(ArrayList<Quiz> quizzes){
        this.quizzes = quizzes;
    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.quiz_list, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);

        for(Quiz quiz: quizzes){
            addQuiz(quiz);
        }

        setListAdapter(adapter);
        adapter.notifyDataSetChanged();


    }

    @Override
    public void onListItemClick(ListView l, View v, int position, long id){
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerQuizFragment(quizzes.get(position))).commit();
    }

    public void addQuiz(Quiz quiz) {

        listItems.add(quiz);
        listItems.sort((o2, o1) -> {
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
    }
}
