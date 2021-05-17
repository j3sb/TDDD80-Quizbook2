package com.example.quizbook2.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.LoginToken;
import com.example.quizbook2.request.data.Quiz;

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

    @Override
    public void onViewCreated (View view,
                               Bundle savedInstanceState){
        Button register = (Button) getView().findViewById(R.id.register);
        register.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {

                EditText username = getView().findViewById(R.id.username_login);
                EditText password = getView().findViewById(R.id.password_login);

                Map<String, String> headers = new HashMap();
                headers.put("username", username.getText().toString());
                headers.put("password", password.getText().toString());
                System.out.println(headers.get("username"));

                StandartRequest.getInstance(getContext()).newRequestToQueue(getString(R.string.server_url) + getString(R.string.register), Request.Method.POST,
                        LoginToken.class,
                        headers,
                        response -> {
                            System.out.println("got reponse" + response);
                            System.out.println(response.getId());
                        });
            }
        });
    }
}
