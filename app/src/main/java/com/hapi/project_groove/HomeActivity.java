package com.hapi.project_groove;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Menu;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.navigation.NavigationView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hapi.project_groove.databinding.ActivityHomeBinding;
import com.hapi.project_groove.util.StatusBarUtil;

public class HomeActivity extends AppCompatActivity {

    private AppBarConfiguration mAppBarConfiguration;
    private ActivityHomeBinding binding;
    private TextView nameTextView;
    private TextView emailTextView;

    private static boolean isFlip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.appBarHome.toolbar);
        binding.appBarHome.fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
            }
        });

        StatusBarUtil.setStatusBarColor(this,getResources().getColor(R.color.color1));

        DrawerLayout drawer = binding.drawerLayout;
        NavigationView navigationView = binding.navView;

        View headerView = navigationView.getHeaderView(0);

        nameTextView = headerView.findViewById(R.id.name);
        emailTextView = headerView.findViewById(R.id.email);

        loadUserData();

        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.
        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_home,R.id.nav_gallery,R.id.nav_order, R.id.nav_single_product)
                .setOpenableLayout(drawer)
                .build();
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home);
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        NavigationUI.setupWithNavController(navigationView, navController);



        int[] flipCount = {0};
        SensorManager sensorManager  = (SensorManager) getSystemService(Context.SENSOR_SERVICE);

        if(sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null){
            Log.i("logTP","ACCELEROMETER Sensor found");
            Sensor sensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

            SensorEventListener sensorEventListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float value[] = event.values;
                    float z = value[2];
//                            Log.i("App17Log",String.valueOf(z));
                    if(z <= -5 && !isFlip){
                        ++flipCount[0];

                        if (flipCount[0] == 1) {
                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    flipCount[0] = 0;
                                }
                            }, 3500);
                        }

                        if (flipCount[0] == 4) {
                            Log.d("logTP", "open report alert");
                            Toast.makeText(HomeActivity.this, "open report alert", Toast.LENGTH_SHORT).show();
                            LayoutInflater layoutInflater = LayoutInflater.from(HomeActivity.this);
                            View alert = layoutInflater.inflate(R.layout.contact_us_layout, null, false);

                            Button button = alert.findViewById(R.id.call_button);

                            button.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {

                                    try {
                                        Intent intent = new Intent(Intent.ACTION_CALL);
                                        intent.setData(Uri.parse("tel:0718287452"));

                                        if (ContextCompat.checkSelfPermission(HomeActivity.this, android.Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                                            startActivity(intent);
                                        } else {
                                            ActivityCompat.requestPermissions((AppCompatActivity) HomeActivity.this, new String[]{Manifest.permission.CALL_PHONE}, 1); // Replace 1 with a request code
                                        }

                                    } catch (SecurityException e) {
                                        Toast.makeText(HomeActivity.this, "Call permission is required.", Toast.LENGTH_SHORT).show();
                                        e.printStackTrace();
                                    } catch (android.content.ActivityNotFoundException e) {
                                        Toast.makeText(HomeActivity.this, "Could not make the call.", Toast.LENGTH_SHORT).show();
                                        e.printStackTrace();
                                    }

                                }
                            });

                            new AlertDialog.Builder(HomeActivity.this).setView(alert).show();
                        }

                        Log.i("logTP","Flip");
                        isFlip=true;

                    }
                    if(z > 9 && isFlip){
                        Log.i("logTP","Normal");
                        isFlip=false;
                    }

                }

                @Override
                public void onAccuracyChanged(Sensor sensor, int accuracy) {

                }
            };

            sensorManager.registerListener(sensorEventListener,sensor,SensorManager.SENSOR_DELAY_NORMAL);

        } else
            Log.i("App17Log","ACCELEROMETER Sensor not found");



//        TextView welcomeTextView = findViewById(R.id.welcomeTextView); // Replace with your TextView ID
//        welcomeTextView.setText("Welcome, " + firstName + " " + lastName + "!");

        // ... display other user data as needed





    }

    private void loadUserData(){
        SharedPreferences preferences = getSharedPreferences("LoginSession",MODE_PRIVATE);
        String name = preferences.getString("name",null);
        String email = preferences.getString("email",null);

        if (name != null && email != null){
            nameTextView.setText(name);
            emailTextView.setText(email);
        } else {
            nameTextView.setText("Shop Groovey");
            emailTextView.setText("example@gmail.com");
        }

        if (name != null || email != null){
            String userId = FirebaseAuth.getInstance().getUid();

            if (userId != null){
                FirebaseFirestore firestore = FirebaseFirestore.getInstance();
                firestore.collection("users")
                        .document(userId)
                        .get()
                        .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                            @Override
                            public void onSuccess(DocumentSnapshot documentSnapshot) {
                                if (documentSnapshot.exists()){
                                    String userName = documentSnapshot.getString("name");
                                    String userEmail = documentSnapshot.getString("email");

                                    nameTextView.setText(userName);
                                    emailTextView.setText(userEmail);

                                    SharedPreferences.Editor editor = getSharedPreferences("user_data", MODE_PRIVATE).edit();
                                    editor.putString("name", userName);
                                    editor.putString("email", userEmail);
                                    editor.apply();
                                }
                            }
                        })
                        .addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {
                                Toast.makeText(HomeActivity.this,"Error",Toast.LENGTH_SHORT).show();
                            }
                        });

            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.home, menu);
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_home);
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }
}