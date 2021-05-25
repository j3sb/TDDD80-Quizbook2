package com.example.quizbook2.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.LoginToken;
import com.example.quizbook2.request.data.RegisterId;

public class LoginFragment extends Fragment {


    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.login_screen, container, false);
    }

    private void login(){
        // get the entered username and password
        EditText usernameText = getView().findViewById(R.id.username_login);
        EditText passwordText = getView().findViewById(R.id.password_login);
        String username = usernameText.getText().toString();
        String password = passwordText.getText().toString();

        // send the login request
        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.login) + username + "/" +
                        password,
                Request.Method.POST,
                LoginToken.class,
                null,
                response -> {
                    // save credentials and token
                    SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
                    SharedPreferences.Editor edit = preferences.edit();
                    edit.putString("username", username);
                    edit.putString("password", password);
                    edit.putString("loginToken", response.getToken());
                    edit.putString("uID", String.valueOf(response.getId()));
                    edit.commit();

                    // notify user that it was successful
                    TextView loginMessage = getView().findViewById(R.id.loggedInMessage);
                    loginMessage.setText(getString(R.string.login_succes));
                },
                error -> {
                    // notify user that it was NOT successful
                    TextView loginMessage = getView().findViewById(R.id.loggedInMessage);
                    loginMessage.setText(getString(R.string.login_fail));
                });
    }

    @Override
    public void onViewCreated (@NonNull View view,
                               Bundle savedInstanceState){
        // register button
        Button register = getView().findViewById(R.id.register);
        register.setOnClickListener(v -> {

            EditText usernameText = getView().findViewById(R.id.username_login);
            EditText passwordText = getView().findViewById(R.id.password_login);
            String username = usernameText.getText().toString();
            String password = passwordText.getText().toString();

            // send register request
            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.register) + username + "/" +
                            password,
                    Request.Method.POST,
                    RegisterId.class,
                    null,
                    response -> {
                        // login when the user is created
                        login();
                    },
                    null);
        });

        // login button
        Button login = getView().findViewById(R.id.login);
        login.setOnClickListener(v -> login());
    }
}
