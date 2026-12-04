package com.example.frontend;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentAddCommentBinding;

import org.json.JSONException;
import org.json.JSONObject;

public class AddCommentFragment extends Fragment {

    private FragmentAddCommentBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAddCommentBinding.inflate(getLayoutInflater());
        CustomRequests customRequests = new CustomRequests();
        binding.addComment.setOnClickListener(new View.OnClickListener() {
            //Adds a listener on the comment button
            //This adds the comment to the database
            @Override
            public void onClick(View v) {
                RequestQueue RQ = Volley.newRequestQueue(getContext());
                JSONObject data = new JSONObject(); // Create a Jsonobj that will be sent in the volley request containing all data about the comment

                try {
                    //Data is added to comment
                    data.put("user_id", ActiveUser.getID());
                    data.put("comment", binding.commentText.getText().toString());
                    data.put("post_id", getArguments().getInt("PostID"));
                } catch (JSONException e){
                    throw new RuntimeException(e);
                }

                RQ.add(customRequests.doPostRequest(Request.Method.POST, "/post/comment", data, (info) -> {
                    //Sends a volley request with the Jsonobj
                    //Then navigate back to the comment page to show all updated comments
                    Navigation.findNavController(getView()).navigate(AddCommentFragmentDirections.actionAddCommentFragmentToCommentFragment(getArguments().getInt("PostID")));

                }));

            }
        });
        return binding.getRoot();
    }
}