package com.example.frontend;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentProfileBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class ProfileFragment extends Fragment {
    private FragmentProfileBinding binding;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(getLayoutInflater());
        TextView username = binding.ActiveUserName;
        //Sets text of username of activeuser on profile fragment
        username.setText("Welcome " + ActiveUser.getNAME());

        binding.followUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                JSONObject data = new JSONObject();
                RequestQueue RQ = Volley.newRequestQueue(getContext());

                CustomRequests customRequests = new CustomRequests();
                RQ.add(customRequests.doGetRequest(Request.Method.GET, "/user/"+ binding.userId2Name.getText().toString().trim(), (info)->{
                    //Sends volley request to follow user if user exists
                    JSONObject jsonObject;
                    try {
                        jsonObject = new JSONObject(info);
                        RQ.add(customRequests.doPostRequest(Request.Method.POST, "/user/"+ActiveUser.getID()+"/becomefriends/"+jsonObject.get("userid"), new JSONObject(), (res)->{
                            Navigation.findNavController(getView()).navigate(ProfileFragmentDirections.actionProfileFragmentToHomeFragment("info"));
                        }));
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }));
            }
        });
        return binding.getRoot();
    }
}