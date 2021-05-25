package com.example.quizbook2.request;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.LruCache;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.ImageLoader;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class StandartRequest {
    private static StandartRequest instance;
    private RequestQueue requestQueue;
    private ImageLoader imageLoader;
    private Context ctx;
    private Response.ErrorListener errListener;

    private StandartRequest(Context context) {
        ctx = context;
        requestQueue = getRequestQueue();

        imageLoader = new ImageLoader(requestQueue,
                new ImageLoader.ImageCache() {
                    private final LruCache<String, Bitmap>
                            cache = new LruCache<>(20);

                    @Override
                    public Bitmap getBitmap(String url) {
                        return cache.get(url);
                    }

                    @Override
                    public void putBitmap(String url, Bitmap bitmap) {
                        cache.put(url, bitmap);
                    }
                });

        errListener = Throwable::printStackTrace;
    }

    public static synchronized StandartRequest getInstance(Context context) {
        if (instance == null) {
            instance = new StandartRequest(context);
        }
        return instance;
    }

    public RequestQueue getRequestQueue() {
        if (requestQueue == null) {
            // getApplicationContext() is key, it keeps you from leaking the
            // Activity or BroadcastReceiver if someone passes one in.
            requestQueue = Volley.newRequestQueue(ctx.getApplicationContext());
        }
        return requestQueue;
    }

    public <T> void addToRequestQueue(Request<T> req) {
        getRequestQueue().add(req);
    }

    // custom function, the rest is copied from volleys documentation on android dev.
    public <T> void newRequestToQueue(String url, int method, Class<T> clazz,  String token,  Response.Listener<T> listener, Response.ErrorListener errorListener){
        // init headers to contain token if set
        Map<String, String> headers = null;
        if(token != null){
            headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + token);
        }

        // set default error listener if null was given
        if(errorListener == null){
            errorListener = errListener;
        }

        // create request
        GsonRequest<T> request = new GsonRequest<>(url,
                method,
                clazz,
                headers,
                listener,
                errorListener);

        // add to queue
        addToRequestQueue(request);
    }

    public ImageLoader getImageLoader() {
        return imageLoader;
    }
}
