package com.example.frontend;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentCommentBinding;
import com.example.frontend.databinding.FragmentHomeBinding;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.HashMap;


public class CommentFragment extends Fragment implements Mylistener {
    private FragmentCommentBinding binding;
    private ArrayList<HashMap> allComments;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCommentBinding.inflate(getLayoutInflater());

        RecyclerView Comment_rv = binding.CommentListPH;
        RequestQueue RQ = Volley.newRequestQueue(getContext());

        ArrayList<HashMap> data = new ArrayList<>(); // Creates a hashmap for key value pairs
        CommentPageAdapter Newadapter = new CommentPageAdapter();

        Comment_rv.setLayoutManager(new LinearLayoutManager(getContext()));
        Comment_rv.setAdapter(Newadapter);
        Newadapter.setListener(this);
        CustomRequests customRequests = new CustomRequests();

        RQ.add(customRequests.doGetRequest(Request.Method.GET, "/post/" + getArguments().getInt("PostID") + "/get/comments", (info)->{
            //Sends a volley get request to retrieve all comments for a posts.
            //Send data to comment class to parse the Jsonobj that is recieved
            Gson gson = new Gson();
            Comments comments = gson.fromJson(info, Comments.class);

            allComments = comments.getComments();

            for(HashMap comment: allComments) {
                //Loop through all items in allcomments and adds them to data
                //This adds all comments to the fragment
                data.add(comment);
            }

            Newadapter.setLocalData(data, binding.getRoot());
        }));

        binding.AddCommentBtn.setOnClickListener(new View.OnClickListener() {
            //Adds listener to addCommentBtn which takes user to the page with all comments
            @Override
            public void onClick(View v) {
                //Navigate to page with all comments including the button to add more comments
                Navigation.findNavController(getView()).navigate(CommentFragmentDirections.actionCommentFragmentToAddCommentFragment(getArguments().getInt("PostID")));
            }
        });
        return binding.getRoot();
    }
    @Override
    public void onClick(View v) {
        //Boilderplate code from Mylistener class
    }
}