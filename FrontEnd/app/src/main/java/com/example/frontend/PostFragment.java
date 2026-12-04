package com.example.frontend;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.core.app.ActivityCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import android.provider.MediaStore;
import android.Manifest;
import android.content.pm.PackageManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;


import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.example.frontend.databinding.FragmentPostBinding;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Base64;
import java.util.List;
import java.util.concurrent.TimeoutException;


public class PostFragment extends Fragment{

    private FragmentPostBinding binding;
    private final int REQUEST_CODE = 22;
    private LocationManager locationManager;
    private LocationListener locationListener;
    private Location myLocation;
    private ImageView imageView;
    private ImageButton btnPic;
    private ImageButton uploadBtn;
    private TextView captionText;
    private TextView taggedUsers;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        LayoutInflater lf = getActivity().getLayoutInflater();
        binding = FragmentPostBinding.inflate(getLayoutInflater());
        locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

        btnPic = binding.btnCamera;
        imageView = binding.imageView1;
        uploadBtn = binding.uploadButton;
        captionText = binding.captionText;
        taggedUsers = binding.taggedUserText;

        locationListener = new LocationListener() {
            @Override
            //Listens for when location changes
            public void onLocationChanged(@NonNull Location location) {
                myLocation = location;
            }
        };

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 22);
        } else {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
        }


        btnPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                startActivityForResult(cameraIntent, REQUEST_CODE);
            }
        });
        return binding.getRoot();
    }
    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        RequestQueue RQ = Volley.newRequestQueue(getContext());
        MainActivity mainActivity = (MainActivity) getActivity();
        JSONObject postData = new JSONObject();
        String address = null;

        //If use has accepted then use location
        if(requestCode == REQUEST_CODE && resultCode == getActivity().RESULT_OK){
            Bitmap photoPH = (Bitmap) data.getExtras().get("data");
            imageView.setImageBitmap(photoPH);

            //Converts image to bitmap and also to base64 so that the image can be saved in the database
            BitmapDrawable drawable = (BitmapDrawable) imageView.getDrawable();
            Bitmap bitmap = drawable.getBitmap();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG,100,bos);
            byte[] bb = bos.toByteArray();
            String image = Base64.getEncoder().encodeToString(bb);

            Geocoder geocoder = new Geocoder(getContext());
            //Translates gps coords to address
            try {
                List<Address> addressList = geocoder.getFromLocation(myLocation.getLatitude(), myLocation.getLongitude(), 1);
                address = addressList.get(0).getAddressLine(0);
                Log.v("Address", address);
            } catch (IOException e) {
                e.printStackTrace();
            } catch (NullPointerException e){
                Log.v("Error", e.getMessage());
            }

            try {
                //Adds key value pairs to data
                postData.put("picture", image);
                postData.put("location", address );
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }

        }else {
            Toast.makeText(getActivity(), "Cancelled", Toast.LENGTH_SHORT).show();
            super.onActivityResult(requestCode, resultCode, data);

        }
        uploadBtn.setVisibility(View.VISIBLE);

        uploadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    //Adds key value pairs to data
                    postData.put("posted_by", ActiveUser.getNAME());
                    postData.put("caption", captionText.getText().toString());
                    //postData.put("tagged_users", taggedUsers.getText().toString());
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                CustomRequests customRequests = new CustomRequests();
                RQ.add(customRequests.doPostRequest(Request.Method.POST, "/post/image", postData, (info)->{
                    //Sends volley Post request with post data
                    Navigation.findNavController(getView()).navigate(PostFragmentDirections.actionPostFragmentToHomeFragment("info"));
                }));
            }
        });



    }
    @SuppressLint("MissingPermission")
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        //User must allow the use of location otherwise no location data will be useds
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if(requestCode == 22){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);

            } else{
                //Nada no location for you mister!!!!
            }

        }
    }


}

