package com.example.frontend;

import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;

public class Posts {
    //This class handles looping through each Jsonobj that is retrieved from the Jsonobj and parses them so that the frontend can use the details of each object.

    private ArrayList<PostInfo> posts;

    public void setPosts(ArrayList<PostInfo> posts){
        this.posts = posts;
    }

    public ArrayList<HashMap> getPosts(){

        ArrayList<HashMap> arrayList = new ArrayList<>();

        for (PostInfo postInfo: posts){
            HashMap<String,String> PostDetails = new HashMap<String, String>();
            PostDetails.put("id", postInfo.getId());
            PostDetails.put("name", postInfo.getName());
            PostDetails.put("media", postInfo.getMedia());
            PostDetails.put("caption", postInfo.getCaption());
            PostDetails.put("location", postInfo.getLocation());
            arrayList.add(PostDetails);
        }
        return arrayList;
//        ArrayList<String> arrayList = new ArrayList<>();
//
//        for (PostInfo postInfo : Posts){
//            arrayList.add(postInfo.getName());
//            arrayList.add(postInfo.getMedia());
//            arrayList.add(postInfo.getCaption());
//            arrayList.add(postInfo.getLocation());
//        }
//        return arrayList;

    }



}
