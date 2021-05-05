package com.example.quizbook2.activity;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.quizbook2.R;

public class Hamburger_menu extends ArrayAdapter<Hamburger_data> {

    Context mContext;
    int layoutResourceId;
    Hamburger_data data[];

    public Hamburger_menu(Context mContext, int layoutResourceId, Hamburger_data[] data) {

        super(mContext, layoutResourceId, data);
        System.out.println(layoutResourceId);
        this.layoutResourceId = layoutResourceId;
        this.mContext = mContext;
        this.data = data;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        System.out.println("getView");

        LayoutInflater inflater = ((Activity) mContext).getLayoutInflater();
        View listItem = inflater.inflate(layoutResourceId, parent, false);

        ImageView imageViewIcon = listItem.findViewById(R.id.imageViewIcon);
        TextView textViewName = listItem.findViewById(R.id.textViewName);

        Hamburger_data folder = data[position];


        imageViewIcon.setImageResource(folder.icon);
        textViewName.setText(folder.name);

        System.out.println("getView end");
        return listItem;
    }
}
