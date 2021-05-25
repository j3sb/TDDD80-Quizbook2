package com.example.quizbook2.activity;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.User;
import com.example.quizbook2.request.data.Users;

import java.util.ArrayList;
import java.util.List;

public class SearchFragment extends Fragment {
    //LIST OF ARRAY STRINGS WHICH WILL SERVE AS LIST ITEMS
    List<String> listItems = new ArrayList<>();
    ArrayList<User> listUser;

    //DEFINING A STRING ADAPTER WHICH WILL HANDLE THE DATA OF THE LISTVIEW
    ArrayAdapter<String> adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.search, container, false);
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        // set resultList adapter
        ListView resultList = getView().findViewById(R.id.results);
        adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        resultList.setAdapter(adapter);

        // send search requests on each update of the search input
        EditText searchInput = getView().findViewById(R.id.search_bar);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // convert to string
                String search = s.toString();
                // send request if search is not empty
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

        // open the users profile when clicking on him
        resultList.setOnItemClickListener((parent, view, position, id) -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listUser.get(position).getId())).commit();
        });
    }

    private void showUsers(Users users){
        listUser = users.getUsers();

        // remove old users
        while(listItems.size() != 0){
            listItems.remove(0);
        }

        // add new users
        for (User user: users.getUsers()) {
            listItems.add(user.getUsername());
        }

        // show new users
        adapter.notifyDataSetChanged();
    }
}
