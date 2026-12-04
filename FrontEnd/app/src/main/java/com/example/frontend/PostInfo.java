package com.example.frontend;

public class PostInfo {
    //This class handles getting and setting data for the posts that retrieved from the Volley request

    private String name;
    private String media;
    private String location;
    private String caption;
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMedia(String media) {
        this.media = media;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }


    public String getName() {
        return name;
    }

    public String getMedia() {
        return media;
    }

    public String getLocation() {
        return location;
    }

    public String getCaption() {
        return caption;
    }

}
