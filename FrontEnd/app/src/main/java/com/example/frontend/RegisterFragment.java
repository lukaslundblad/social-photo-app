package com.example.frontend;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentRegisterBinding;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;


public class RegisterFragment extends Fragment{

    private FragmentRegisterBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentRegisterBinding.inflate(getLayoutInflater());

        binding.registerAccountButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity mainActivity = (MainActivity) getActivity();

                JSONObject data = new JSONObject();
                RequestQueue RQ = Volley.newRequestQueue(getContext());

                try {
                    data.put("username", binding.nameField.getText().toString());
                    data.put("password", binding.passwordField.getText().toString());

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                CustomRequests customRequests = new CustomRequests();
                RQ.add(customRequests.doPostRequest(Request.Method.POST, "/user/register",data, (info)->{
                    //Sends volley request to create a new user
                    String name;
                    int id;
                    try {
                        name = info.getString("name");
                        id = (int) info.get("id");
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    mainActivity.registerAccount(v, name, id);
                }));
            }
        });
        return binding.getRoot();
    }
}