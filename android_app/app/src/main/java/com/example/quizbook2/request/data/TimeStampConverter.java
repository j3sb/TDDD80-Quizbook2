package com.example.quizbook2.request.data;

import java.util.Date;

public class TimeStampConverter {
    public static Date parse(String time){
        return new Date((long) (Float.parseFloat(time) * 1000L));
    }
}
