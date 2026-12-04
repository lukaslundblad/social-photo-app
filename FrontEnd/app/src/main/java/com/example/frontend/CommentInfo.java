package com.example.frontend;

public class CommentInfo {
    //This class handles getting and setting data for the comments that retrieved from the Volley request
    private String comment;
    private String user_id;

    public String getComment() {
        return comment;
    }
    public String getUser_id() {
        return user_id;
    }


    public void setComment(String comment) {
        this.comment = comment;
    }
    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

}
