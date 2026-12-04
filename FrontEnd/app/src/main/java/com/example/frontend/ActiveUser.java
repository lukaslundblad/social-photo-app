package com.example.frontend;

public class ActiveUser {
    //This is a simpleton class which holds information about the current user so other classes can easily access user info.
    public static int ID;
    public static String NAME;


    public static int getID() {
        return ID;
    }
    public static String getNAME() {
        return NAME;
    }

    public static void setID(int ID) {
        ActiveUser.ID = ID;
    }
    public static void setNAME(String NAME) {
        ActiveUser.NAME = NAME;
    }

}
