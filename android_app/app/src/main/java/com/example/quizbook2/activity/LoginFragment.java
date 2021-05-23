package com.example.quizbook2.activity;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.Volley;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.LoginToken;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.RegisterId;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginFragment extends Fragment {


    @Override
    public View onCreateView(
            LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        super.onCreateView(inflater, container, savedInstanceState);

        return inflater.inflate(R.layout.login_screen, container, false);
    }

    private void login(){
        EditText usernameText = getView().findViewById(R.id.username_login);
        EditText passwordText = getView().findViewById(R.id.password_login);
        String username = usernameText.getText().toString();
        String password = passwordText.getText().toString();

        StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                        getString(R.string.login) + username + "/" +
                        password,
                Request.Method.POST,
                LoginToken.class,
                null,
                response -> {
                    System.out.println("got reponse" + response);
                    System.out.println(response.getToken());

                    SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
                    SharedPreferences.Editor edit = preferences.edit();
                    System.out.println(username);
                    edit.putString("username", username);
                    System.out.println(password);
                    edit.putString("password", password);
                    edit.putString("loginToken", response.getToken());
                    edit.putString("uID", String.valueOf(response.getId()));
                    edit.commit();



                    /*
                    SharedPreferences sp1 = getActivity().getSharedPreferences("Login", Context.MODE_PRIVATE);
                    SharedPreferences.Editor sp1Editor = sp1.edit();
                    System.out.println(username + " " + password);
                    sp1Editor.putString("username", username);
                    sp1Editor.putString("password", password);
                    sp1Editor.putString("loginToken", response.getToken());
                    sp1Editor.commit();
                    */

                    TextView loginMessage = getView().findViewById(R.id.loggedInMessage);
                    loginMessage.setText(getString(R.string.login_succes));
                },
                error -> {
                    TextView loginMessage = getView().findViewById(R.id.loggedInMessage);
                    loginMessage.setText(getString(R.string.login_fail));
                });
    }

    @Override
    public void onViewCreated (View view,
                               Bundle savedInstanceState){

        SharedPreferences sp2 = getActivity().getSharedPreferences("Login", getContext().MODE_PRIVATE);
        System.out.println(sp2.getString("username", null));

        // register button
        Button register = (Button) getView().findViewById(R.id.register);
        register.setOnClickListener(v -> {

            EditText usernameText = getView().findViewById(R.id.username_login);
            EditText passwordText = getView().findViewById(R.id.password_login);
            String username = usernameText.getText().toString();
            String password = passwordText.getText().toString();

            StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.register) + username + "/" +
                            password,
                    Request.Method.POST,
                    RegisterId.class,
                    null,
                    response -> {
                        System.out.println("got reponse" + response);
                        System.out.println(response.getId());



                        login();
                    },
                    null);
        });

        // login button
        Button login = (Button) getView().findViewById(R.id.login);
        login.setOnClickListener(v -> {login();});
    }
}
