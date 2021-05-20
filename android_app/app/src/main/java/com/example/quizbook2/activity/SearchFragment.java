package com.example.quizbook2.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.ListFragment;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.User;
import com.example.quizbook2.request.data.Users;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<String> listItems = new ArrayList<String>();
    ArrayList<User> listUser;

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;

    private ArrayList<Quiz> quizzes;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);
        System.out.println("searchfrag oncreateview");


        return inflater.inflate(R.layout.search, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);


        ListView resultList = getView().findViewById(R.id.results);
        adapter = new ArrayAdapter<String>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        resultList.setAdapter(adapter);

        EditText searchInput = (EditText) getView().findViewById(R.id.search_bar);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                System.out.println("text changed, requesting...");
                String search = s.toString();
                if(!search.isEmpty()){
                    StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.search_for) + s,
                            Request.Method.GET,
                            Users.class,
                            null,
                            response -> {
                                System.out.println("got response " + response);
                                showUsers(response);
                            },
                            null
                    );
                }

            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        resultList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position,
                                    long id) {
                FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listUser.get(position).getId())).commit();
            }
        });
    }

    private void showUsers(Users users){
        listUser = users.getUsers();
        //listItems = new ArrayList<>();
        while(listItems.size() != 0){
            listItems.remove(0);
        }
        for (User user: users.getUsers()) {
            listItems.add(user.getUsername());
        }
        //listItems.add("ad");
        adapter.notifyDataSetChanged();
    }
}
