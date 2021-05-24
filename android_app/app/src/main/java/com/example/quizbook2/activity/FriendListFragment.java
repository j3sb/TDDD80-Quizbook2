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

import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.ListFragment;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Follows;
import com.example.quizbook2.request.data.Friends;
import com.example.quizbook2.request.data.User;

import java.util.ArrayList;
import java.util.List;

public class FriendListFragment extends ListFragment {
    private List<String> listItems = new ArrayList<String>();

    private ArrayAdapter<String> adapter;
    private ArrayList<User> listFriends = new ArrayList<>();
    private ArrayList<User> listFollows = new ArrayList<>();
    private ArrayList<User> users = new ArrayList<>();
    private boolean showingFriends;

    public FriendListFragment(){

    }

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.friend_list, container, false);
    }
    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        String token = preferences.getString("loginToken", null);
        Button friends = (Button) getView().findViewById(R.id.friend_list);
        friends.setOnClickListener(v -> {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.get_friends),
                    Request.Method.GET,
                    Friends.class,
                    token,
                    response -> {
                        listFriends.clear();
                        showingFriends = true;
                        System.out.println(response);
                        listItems.clear();
                        for(User user: response.getFriends()){
                            addQuiz(user.getUsername());
                            listFriends.add(user);
                            adapter.notifyDataSetChanged();
                        }

                    },
                    null
            );
        });
        Button follows = (Button) getView().findViewById(R.id.follow_list);
        follows.setOnClickListener(v -> {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.get_follows),
                    Request.Method.GET,
                    Follows.class,
                    token,
                    response -> {
                        listFollows.clear();
                        showingFriends = false;
                        listItems.clear();
                        for(User user: response.getFollows()){
                            addQuiz(user.getUsername());
                            listFollows.add(user);
                            adapter.notifyDataSetChanged();
                        }

                    },
                    null
            );
        });


        friends.callOnClick();

        adapter = new ArrayAdapter<String>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);
        adapter.notifyDataSetChanged();


    }
    @Override
    public void onListItemClick(ListView l, View v, int position, long id){
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        if(showingFriends)
            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listFriends.get(position).getId())).commit();
        else
            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listFollows.get(position).getId())).commit();
    }

    public void addQuiz(String quizTitle) {

        listItems.add(quizTitle);
    }
}
