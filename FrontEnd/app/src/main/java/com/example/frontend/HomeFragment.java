package com.example.frontend;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentHomeBinding;
import com.example.frontend.databinding.FragmentPostBinding;
import com.google.gson.Gson;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HomeFragment extends Fragment implements Mylistener {
    private FragmentHomeBinding binding;
    private ArrayList<HashMap> allPosts;

    private MainActivity activity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        activity = (MainActivity) getActivity();

        binding = FragmentHomeBinding.inflate(getLayoutInflater());
        RecyclerView Post_rv = binding.PostListPH;
        RequestQueue RQ = Volley.newRequestQueue(getContext());


        ArrayList<HashMap> data = new ArrayList<>();
        PostPageAdapter Newadapter = new PostPageAdapter();

        Post_rv.setLayoutManager(new LinearLayoutManager(getContext()));
        Post_rv.setAdapter(Newadapter);
        Newadapter.setListener(this);

        CustomRequests customRequests = new CustomRequests();
        RQ.add(customRequests.doGetRequest(Request.Method.GET, "/posts/getall/"+ActiveUser.getID(), (info)-> {
            //Loads all posts on the homepage from volley request
            Log.v("",""+info);
            Gson gson = new Gson();
            Posts posts = gson.fromJson(info, Posts.class);
            allPosts = posts.getPosts();

            for(HashMap post: allPosts) {
                data.add(post);
            }
            Newadapter.setLocalData(data, binding.getRoot());
        }));
        return binding.getRoot();
    }

    @Override
    public void onClick(View v) {
        RequestQueue RQ = Volley.newRequestQueue(getContext());

        if (R.id.Like_button == v.getId()){
            //Handles clicking on the the like button
            //each post has a unique id on the like button which is used to check if a user has liked a post already
            ImageButton btnID = v.findViewById(R.id.Like_button);
            CustomRequests customRequests = new CustomRequests();
            RQ.add(customRequests.doPostRequest(Request.Method.POST, ("/post/" + btnID.getTag(R.id.postID) + "/like/" + ActiveUser.getID()), new JSONObject(), (info) -> {}));

            if (v.getTag(R.string.status) == "unclicked") { //Button is not clicked
                activity.registerLike(v);
            }else{
                activity.registerUnLike(v);
            }
        }
        else if(R.id.Comment_button == v.getId()){
            //Naviaget to comment page
            //ImageButton commentbtn = v.findViewById(R.id.Comment_button);
            activity.navToComment(v, ActiveUser.getID());
        }
    }
}