package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.fragment.app.ListFragment;

import com.example.quizbook2.R;

import java.util.ArrayList;
import java.util.List;

public class QuizListFragment extends ListFragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<String> listItems=new ArrayList<String>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;

    String[] quizTitles;
    /*public QuizList(QUIZZES){
    }
*/
    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("fraglist oncreateview ------------------------------------------------------------------");




        /*
        for(String quizName: quizzes.Title){
            addQuiz(view, quizName);
        }
         */
        return inflater.inflate(R.layout.quiz_list, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        quizTitles = getResources().getStringArray(R.array.quizzes_item_array);
        for(String quizTitle: quizTitles){
            addQuiz(quizTitle);
        }
        /*adapter = ArrayAdapter.createFromResource(getActivity(),
                listItems, android.R.layout.simple_list_item_1);*/
        System.out.println(listItems);
        adapter = new ArrayAdapter<String>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);
        adapter.notifyDataSetChanged();
    }
    public void addQuiz(String quizTitle) {
        listItems.add(quizTitle);
    }
}
