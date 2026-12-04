package com.example.frontend;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;

public class CommentPageAdapter extends RecyclerView.Adapter<CommentPageAdapter.ViewHolder> {

    private ArrayList<HashMap> localData;
    private Mylistener listener;
    private ConstraintLayout layout;

    public CommentPageAdapter(){
        this.localData = new ArrayList<>();
    }
    public void setListener(Mylistener listener){
        this.listener = listener;
    }
    @NonNull
    @Override
    public CommentPageAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        //Inflate view with comment layout
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.comments, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentPageAdapter.ViewHolder holder, int position) {
        //For each comment set Name of user who created comment and content of the comments
        HashMap data = this.localData.get(position);
        holder.name.setText(data.get("id").toString());
        holder.comment.setText(data.get("comment").toString());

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


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView name;
        TextView comment;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.commenter);
            comment = itemView.findViewById(R.id.comment);
        }

        @Override
        public void onClick(View v) {

        }
    }
}
