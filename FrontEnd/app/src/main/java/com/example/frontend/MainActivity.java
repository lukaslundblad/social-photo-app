package com.example.frontend;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavDirections;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;

import com.example.frontend.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavigationBarView Navbar;
    private NavController navController;

    private int ActiveUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        Navbar = binding.bottomNavigationView;

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        NavigationUI.setupWithNavController(bottomNavigationView, navController);

    }

    public void registerLike(View view){
        //if user id in database Liked By don't let them like again.
        ImageButton Like_btn = view.findViewById(R.id.Like_button);
        Like_btn.setImageResource(R.drawable.liked_heart);
        view.setTag(R.string.status, "clicked");
    }
    public void registerUnLike(View view){
        //if user id in database Liked By don't let them like again.
        ImageButton Like_btn = view.findViewById(R.id.Like_button);
        Like_btn.setImageResource(R.drawable.unliked_heart);
        view.setTag(R.string.status, "unclicked");
    }

    public void navToComment(View view, int userID){
        //navigate to comments page
        int postID = Integer.valueOf(String.valueOf(view.getTag()));
        Navigation.findNavController(view).navigate(HomeFragmentDirections.actionHomeFragmentToCommentFragment(postID, userID));
    }

    public void Login(View view, String name, int id){
        //When user logins their id and name are saved in the Active user class
        Log.v("Action", "Login");
        ActiveUser activeUser = new ActiveUser();
        activeUser.setNAME(name);
        activeUser.setID(id);

        NavDirections action = LoginFragmentDirections.actionLoginFragmentToHomeFragment();
        Navigation.findNavController(view).navigate(action);
        Navbar.setVisibility(View.VISIBLE);
    }

    public void navToRegisterPage(View view){
        //Navigate to register page
        Navigation.findNavController(view).navigate(LoginFragmentDirections.actionLoginFragmentToRegisterFragment());
    }

    public void registerAccount(View view, String name, int id){
        //When user has successfully registered an account they are also logged in
        ActiveUser activeUser = new ActiveUser();
        activeUser.setNAME(name);
        activeUser.setID(id);

        Navigation.findNavController(view).navigate(RegisterFragmentDirections.actionRegisterFragmentToHomeFragment("test"));
        Navbar.setVisibility(View.VISIBLE);
    }
}