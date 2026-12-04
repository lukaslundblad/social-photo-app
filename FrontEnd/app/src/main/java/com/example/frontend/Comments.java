package com.example.frontend;

import java.util.ArrayList;
import java.util.HashMap;

public class Comments {
    //This class handles looping through each Jsonobj that is retrieved from the Jsonobj and parses them so that the frontend can use the details of each object.
    private ArrayList<CommentInfo> Comments;

    public void setComments(ArrayList<CommentInfo> Comments) {
        this.Comments = Comments;
    }

    public ArrayList<HashMap> getComments() {

        ArrayList<HashMap> arrayList = new ArrayList<>();

        for (CommentInfo commentInfo : Comments) {
            HashMap<String, String> CommentDetails = new HashMap<String, String>();
            CommentDetails.put("id", commentInfo.getUser_id());
            CommentDetails.put("comment", commentInfo.getComment());

            arrayList.add(CommentDetails);
        }
        return arrayList;
    }
}
