package com.example.quizbook2.activity;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.Response;
import com.example.quizbook2.R;
import com.example.quizbook2.request.StandartRequest;
import com.example.quizbook2.request.data.LoginToken;
import com.example.quizbook2.request.data.Quiz;
import com.example.quizbook2.request.data.Test;

import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private final static int MAIN_MENU = 0;
    private final static int SEARCH = 1;
    private final static int PROFILE = 2;
    private final static int FRIENDS = 3;
    private final static int LOGIN = 4;

    private String[] mNavigationDrawerItemTitles;
    private DrawerLayout mDrawerLayout;
    private ListView mDrawerList;
    Toolbar toolbar;
    private CharSequence mDrawerTitle;
    private CharSequence mTitle;
    ActionBarDrawerToggle mDrawerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.overlay_hamburger_menu);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);


        mTitle = mDrawerTitle = getTitle();
        mNavigationDrawerItemTitles = getResources().getStringArray(R.array.hamburger_menu_items_array);
        mDrawerLayout = findViewById(R.id.drawer_layout);
        mDrawerList = findViewById(R.id.left_drawer);


        setupToolbar();

        Hamburger_data[] drawerItem = new Hamburger_data[mNavigationDrawerItemTitles.length];
        for (int i = 0; i < mNavigationDrawerItemTitles.length; i++) {
            drawerItem[i] = new Hamburger_data(R.drawable.search_foreground, mNavigationDrawerItemTitles[i]);
        }

        //getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        //getSupportActionBar().setHomeButtonEnabled(true);

        Hamburger_menu adapter = new Hamburger_menu(this, R.layout.overlay_list_view_item_row, drawerItem);
        mDrawerList.setAdapter(adapter);
        mDrawerList.setOnItemClickListener(new DrawerItemClickListener());
        mDrawerLayout = findViewById(R.id.drawer_layout);
        //mDrawerLayout.addDrawerListener(mDrawerToggle);
        setupDrawerToggle();

        SharedPreferences sp1 = PreferenceManager.getDefaultSharedPreferences(this);

        String username = sp1.getString("username", null);
        String password = sp1.getString("password", null);

        if(username != null && password != null){
            //login
            StandartRequest.getInstance(this).newRequestToQueue(getString(R.string.server_url) +
                            getString(R.string.login) + username + "/" +
                            password,
                    Request.Method.POST,
                    LoginToken.class,
                    null,
                    response -> {

                        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);
                        SharedPreferences.Editor edit = preferences.edit();
                        edit.putString("loginToken", response.getToken());
                        edit.putString("uID", String.valueOf(response.getId()));
                        edit.commit();


                    },
                    null);
            selectItem(MAIN_MENU);
        }else{
            selectItem(LOGIN);
        }


    }

    private class DrawerItemClickListener implements ListView.OnItemClickListener {

        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            selectItem(position);
        }

    }

    private void selectItem(int position) {

        Fragment fragment = null;

        switch (position) {
            case MAIN_MENU:
                fragment = new MainMenuFragment();
                break;
            case SEARCH:
                fragment = new SearchFragment();
                break;
            case PROFILE:
                fragment = new ProfileFragment(true,-1);
                break;
            case FRIENDS:
                fragment = new FriendListFragment();
                break;
            case LOGIN:
                fragment = new LoginFragment();
                break;

            default:
                break;
        }

        if (fragment != null) {
            FragmentManager fragmentManager = getSupportFragmentManager();
            fragmentManager.beginTransaction().replace(R.id.content_frame, fragment).commit();

            mDrawerList.setItemChecked(position, true);
            mDrawerList.setSelection(position);
            setTitle(mNavigationDrawerItemTitles[position]);
            mDrawerLayout.closeDrawer(mDrawerList);

        } else {
            Log.e("MainActivity", "Error in creating fragment");
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        if (mDrawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public void setTitle(CharSequence title) {
        mTitle = title;
        //getSupportActionBar().setTitle(mTitle);
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        mDrawerToggle.syncState();
    }

    void setupToolbar(){
        toolbar = findViewById(R.id.toolbar);
        //setSupportActionBar(toolbar);
        //getSupportActionBar().setDisplayShowHomeEnabled(true);
    }

    void setupDrawerToggle(){
        mDrawerToggle = new ActionBarDrawerToggle(this,mDrawerLayout,toolbar,R.string.app_name, R.string.app_name);
        //This is necessary to change the icon of the Drawer Toggle upon state change.
        mDrawerToggle.syncState();
    }
}