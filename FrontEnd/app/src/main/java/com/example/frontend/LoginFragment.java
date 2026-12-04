package com.example.frontend;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentLoginBinding;
import org.json.JSONException;
import org.json.JSONObject;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(getLayoutInflater());

        binding.LoginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MainActivity mainActivity = (MainActivity) getActivity();
                JSONObject data = new JSONObject();
                RequestQueue RQ = Volley.newRequestQueue(getContext());

                try {
                    //Adds username and password to data object
                    data.put("username", binding.UsernameField.getText().toString());
                    data.put("password", binding.PasswordField.getText().toString());
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                CustomRequests customRequests = new CustomRequests();
                RQ.add(customRequests.doPostRequest(Request.Method.POST, "/user/login", data, (info)->{
                    //Sends data with volley to backend to check login credentials and
                    Log.v("Info", info.toString());
                    String name;
                    int id;
                    try {
                        name = info.getString("name");
                        id = (int) info.get("id");
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                    mainActivity.Login(v, name, id);
                }));

            }
        });

        binding.RegisterButton.setOnClickListener(new View.OnClickListener() {
            //If user does not have an account this listener takes them to the register user page
            @Override
            public void onClick(View v) {
                MainActivity mainActivity = (MainActivity) getActivity();
                mainActivity.navToRegisterPage(v);
            }
        });
        return binding.getRoot();
    }
}