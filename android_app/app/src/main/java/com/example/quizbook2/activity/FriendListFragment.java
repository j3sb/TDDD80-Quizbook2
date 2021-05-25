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

import androidx.annotation.NonNull;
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
    private List<String> listItems = new ArrayList<>();

    private ArrayAdapter<String> adapter;
    private ArrayList<User> listFriends = new ArrayList<>();
    private ArrayList<User> listFollows = new ArrayList<>();
    private boolean showingFriends;

    public FriendListFragment(){

    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.friend_list, container, false);
    }
    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // get token
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        String token = preferences.getString("loginToken", null);

        // friends button
        Button friends = getView().findViewById(R.id.friend_list);
        friends.setOnClickListener(v -> {
            // request list of friends
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.get_friends),
                    Request.Method.GET,
                    Friends.class,
                    token,
                    response -> {
                        // clear lists
                        listFriends.clear();
                        listItems.clear();

                        // set flag
                        showingFriends = true;

                        // show friends
                        for(User user: response.getFriends()){
                            add(user.getUsername());
                            listFriends.add(user);
                            adapter.notifyDataSetChanged();
                        }

                    },
                    null
            );
        });

        // follow button
        Button follows = getView().findViewById(R.id.follow_list);
        follows.setOnClickListener(v -> {
            // send request
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.get_follows),
                    Request.Method.GET,
                    Follows.class,
                    token,
                    response -> {
                        // clear lists
                        listFollows.clear();
                        listItems.clear();

                        // set flag
                        showingFriends = false;

                        // show follows
                        for(User user: response.getFollows()){
                            add(user.getUsername());
                            listFollows.add(user);
                            adapter.notifyDataSetChanged();
                        }

                    },
                    null
            );
        });

        // programmatically click on the friends button so it shows something when you open the menu
        friends.callOnClick();

        // create and set adapter
        adapter = new ArrayAdapter<>(this.getContext(),
                android.R.layout.simple_list_item_1,
                listItems);
        setListAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onListItemClick(@NonNull ListView l, @NonNull View v, int position, long id){
        // Show the right profile depending on the flags
        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        if(showingFriends)
            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listFriends.get(position).getId())).commit();
        else
            fragmentManager.beginTransaction().replace(R.id.content_frame, new ProfileFragment(false, listFollows.get(position).getId())).commit();
    }

    public void add(String text) {
        listItems.add(text);
    }
}
