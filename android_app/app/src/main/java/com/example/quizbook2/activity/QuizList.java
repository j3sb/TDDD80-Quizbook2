package com.example.quizbook2;

import android.app.ListActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;

import java.util.ArrayList;

public class QuizList extends ListActivity {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    ArrayList<String> listItems=new ArrayList<String>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;

    String[] quizTitles;

    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        setContentView(R.layout.quiz_list);
        quizTitles = getResources().getStringArray(R.array.quizzes_item_array);
        View qList  = findViewById(R.id.quizList);
        for(String quizTitle: quizTitles){
            addQuiz(qList, quizTitle);
        }
        adapter = new ArrayAdapter<String>(this,
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);

        /*
        for(String quizName: quizzes.Title){
            addQuiz(view, quizName);
        }
         */
    }
    public void addQuiz(View v, String quizTitle) {
        listItems.add(quizTitle);
        adapter.notifyDataSetChanged();
    }
}
