package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.Nothing;
import com.example.quizbook2.request.data.User;

public class ProfileFragment extends Fragment {
    private boolean isSelf;
    private int userId;
    private String token;

    public ProfileFragment(){}

    public ProfileFragment(boolean isSelf, int userId){
        this.isSelf = isSelf;
        this.userId = userId;
    }

    private void showUser(User user){
        TextView profileName= getView().findViewById(R.id.profileName);
        TextView profileFriends= getView().findViewById(R.id.profileFriends);
        TextView profileQuizzes= getView().findViewById(R.id.profileQuizzes);
        TextView profileFollowing = getView().findViewById(R.id.profileFollowing);

        String quizzes = getString(R.string.quizzes) + String.valueOf(user.getQuizzes().size());
        String friends = getString(R.string.friends) + String.valueOf( user.getFriends().size());
        String follows = getString(R.string.follows) + String.valueOf( user.getFollows().size());

        profileQuizzes.setText(quizzes);
        profileName.setText(user.getUsername());
        profileFriends.setText(friends);
        profileFollowing.setText(follows);

        FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.profile_quizzes, new QuizListFragment(user.getQuizzes())).commit();
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.profile, container, false);
    }


    @Override
    public void onViewCreated (View view,
                               Bundle savedInstanceState) {

        Button add_friend = getView().findViewById(R.id.add_friend);
        add_friend.setOnClickListener(v -> {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.add_friend) + userId,
                    Request.Method.POST,
                    Nothing.class,
                    token,
                    null,
                    null);
        });

        Button add_follow = getView().findViewById(R.id.add_follow);
        add_follow.setOnClickListener(v -> {
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.add_follow) + userId,
                    Request.Method.POST,
                    Nothing.class,
                    token,
                    null,
                    null);

        });

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());

        token = preferences.getString("loginToken", null);
        System.out.println("token is for profile: " + token);

        if(token == null){
            // toast "not logged in"?
            System.out.println("token is not defined");
        }

        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.get_self),
                Request.Method.GET,
                User.class,
                token,
                response -> {
                    // update button text
                    for (int pending: response.getFriend_requests()){
                        if(pending == userId){
                            add_friend.setText(R.string.pending_request);
                            break;
                        }
                    }
                    for (int friend: response.getFriends()){
                        if(friend == userId){
                            add_friend.setText(R.string.remove_friend_profile);
                            add_friend.setOnClickListener(v -> {
                                StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url)
                                                + getString(R.string.remove_friend) + userId,
                                        Request.Method.POST,
                                        Nothing.class,
                                        token,
                                        null,
                                        null);

                            });
                            break;
                        }
                    }
                    for (int follow: response.getFollows()){
                        if(follow == userId){
                            add_follow.setText(R.string.remove_follow_profile);
                            add_follow.setOnClickListener(v -> {
                                StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url)
                                                + getString(R.string.remove_follow) + userId,
                                        Request.Method.POST,
                                        Nothing.class,
                                        token,
                                        null,
                                        null);

                            });
                            break;
                        }
                    }

                    if (isSelf) {
                        // show user profile
                        showUser(response);
                    }
                },
                null
        );

        if(isSelf){
            add_friend.setVisibility(View.INVISIBLE);
            add_follow.setVisibility(View.INVISIBLE);

        }else{

            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.get_user) + userId,
                    Request.Method.GET,
                    User.class,
                    token,
                    response -> {
                        System.out.println("showing user" + response.getUsername());
                        showUser(response);
                    },
                    null
            );
        }
    }


}
