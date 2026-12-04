package com.example.frontend;

import android.app.Activity;
import android.util.Log;

import androidx.fragment.app.Fragment;

import org.json.JSONObject;

import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;

public class CustomRequests{

    private String url = "http://10.0.2.2:5000"; //Localhost url for Android app


    public interface DataPost{
        void onDataFetched(JSONObject info);
    }

    public interface DataGet{
        void onDataFetced(String info);
    }

    public JsonObjectRequest doPostRequest(int method, String route, JSONObject data, DataPost callback) {
        //This is a general method for Post requests
        //Does send data
        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(method, (url+route), data, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                callback.onDataFetched(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.v("Response", "Failed " + error.getMessage());
            }
        });
        return jsonObjectRequest;
    }

    public StringRequest doGetRequest(int method, String route, DataGet callback) {
        //This is a general method for Get requests.
        //Does not send data
        StringRequest stringRequest = new StringRequest(method, (url + route), new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                callback.onDataFetced(response);
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.v("Response", "Failed " + error.getMessage());
            }
        });
        return stringRequest;
    }


}