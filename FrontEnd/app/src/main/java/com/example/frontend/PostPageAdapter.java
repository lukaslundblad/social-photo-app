package com.example.frontend;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.android.libraries.navigation.internal.hv.r;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;

public class PostPageAdapter extends RecyclerView.Adapter<PostPageAdapter.ViewHolder> {
    private ArrayList<HashMap> localData;
    private Mylistener listener;
    private ConstraintLayout layout;
    public PostPageAdapter(){
        this.localData = new ArrayList<>();
    }

    public void setListener(Mylistener listener){
        this.listener = listener;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.post, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull PostPageAdapter.ViewHolder holder, int position) {
        //Sets name, location, caption and image for each post that loads in
        HashMap data = this.localData.get(position);
        holder.name.setText(data.get("name").toString());
        holder.location.setText(data.get("location").toString());
        holder.caption.setText(data.get("caption").toString());
        holder.profile.setImageResource(R.drawable.home);

        //Sets tags on the like button which is used later to determine is a user has like a post before
        holder.like_btn.setTag(R.id.postID, data.get("id"));
        holder.like_btn.setTag(R.string.status, "unclicked");

        holder.comment_btn.setTag(data.get("id"));

        //Decode the base64 string and converts it to a bitmap to be shown on the post
        byte[] decodedString = Base64.getDecoder().decode(data.get("media").toString());
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        holder.post.setImageBitmap(decodedByte);
        isLiked(holder);

    }

    @Override
    public int getItemCount() {
        return this.localData.size();
    }

    public void setLocalData(ArrayList<HashMap> data, ConstraintLayout layout){
        this.localData = data;
        this.layout = layout;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        TextView name;
        TextView location;
        TextView caption;
        ImageView profile;
        ImageView post;
        ImageButton like_btn;
        ImageButton comment_btn;

        public ViewHolder(@NonNull View itemView){
            super(itemView);
            name = itemView.findViewById(R.id.User_name);
            location = itemView.findViewById(R.id.locationText);
            caption = itemView.findViewById(R.id.captionText);
            profile = itemView.findViewById(R.id.Profile_pic);
            post = itemView.findViewById(R.id.Post_media);

            like_btn = itemView.findViewById(R.id.Like_button);
            comment_btn = itemView.findViewById(R.id.Comment_button);

            like_btn.setOnClickListener(this);
            comment_btn.setOnClickListener(this);

        }
        @Override
        public void onClick(View v) {
            listener.onClick(v);
        }
    }

    public void isLiked(ViewHolder holder){
        CustomRequests customRequests = new CustomRequests();
        RequestQueue RQ = Volley.newRequestQueue(layout.getContext());

        RQ.add(customRequests.doGetRequest(Request.Method.GET, "/post/like/"+ActiveUser.getID()+"/getall", (info) -> {
            JSONArray jsonArray;
            try {
                jsonArray = new JSONArray(info);
                for (int x = 0; x < jsonArray.length(); x++){
                    if (jsonArray.get(x) == Integer.valueOf((String) holder.like_btn.getTag(R.id.postID))){
                        Log.v("","" + R.drawable.liked_heart);
                        holder.like_btn.setImageResource(R.drawable.liked_heart);
                        holder.like_btn.setTag(R.string.status, "clicked");
                    }
                }

            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }));

    }


}
