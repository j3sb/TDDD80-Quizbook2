package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.ListFragment;

import com.example.quizbook2.R;
import com.example.quizbook2.request.data.Quiz;

import java.util.ArrayList;
import java.util.List;

public class QuizListFragment extends ListFragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    private List<Quiz> listItems = new ArrayList<>();

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    private ArrayAdapter<Quiz> adapter;

    private ArrayList<Quiz> quizzes;

    public QuizListFragment(ArrayList<Quiz> quizzes){
        this.quizzes = quizzes;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.quiz_list, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // create and set adapter
        adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);

        // sort list
        quizzes.sort((o2, o1) -> {
            System.out.println(o1.getTimestamp() + " or " + o2.getTimestamp());
            if (o1.getTimestamp().after(o2.getTimestamp())){
                return 1;
            }else if(o1.getTimestamp().before(o2.getTimestamp())){
                return -1;
            }
            return 0;
        });

        // add quiz so it can be shown
        for(Quiz quiz: quizzes){
            addQuiz(quiz);
        }

        // show list of quiz
        adapter.notifyDataSetChanged();


    }

    @Override
    public void onListItemClick(@NonNull ListView l, @NonNull View v, int position, long id){
        // show quiz when you click on it
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.content_frame, new AnswerQuizFragment(quizzes.get(position))).commit();
    }

    public void addQuiz(Quiz quiz) {
        // add quiz to listItems
        listItems.add(quiz);

        // show quiz
        adapter.notifyDataSetChanged();
    }
}
