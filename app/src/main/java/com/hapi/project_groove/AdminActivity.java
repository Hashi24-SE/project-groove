package com.hapi.project_groove;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hapi.project_groove.util.IntentUtil;
import com.hapi.project_groove.util.StatusBarUtil;


public class AdminActivity extends AppCompatActivity {

    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addProduct), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        StatusBarUtil.setStatusBarColor(this, getResources().getColor(R.color.color1));

        firestore = FirebaseFirestore.getInstance();

        EditText adminEmail = findViewById(R.id.adminEmailEditText);
        EditText adminPassword = findViewById(R.id.adminPasswordEditText);


        Button adminLogin = findViewById(R.id.adminLoginButton);
        adminLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String aEmail = adminEmail.getText().toString();
                String aPassword = adminPassword.getText().toString();

                if (aEmail.isEmpty()) {
                    Toast.makeText(AdminActivity.this, "Enter a Valid Email Address", Toast.LENGTH_LONG).show();
                    return;
                }
                if (aPassword.isEmpty() || aPassword.length() < 6) {
                    Toast.makeText(AdminActivity.this, "Password must be at least 6 characters", Toast.LENGTH_LONG).show();
                    return;
                }

                firestore
                        .collection("admin")
                        .document("8Uf6zNcoPJwYgvC4cHEd")
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                if (task.isSuccessful()){

                                    DocumentSnapshot document = task.getResult();

                                    if (document.exists()){
                                        String storedemail = document.getString("email");
                                        String storedpassword = document.getString("password");

                                        if (storedemail != null && storedpassword != null && storedemail.equals(aEmail) && storedpassword.equals(aPassword)){
                                            IntentUtil.startActivity(AdminActivity.this, AdminPanel.class);
                                        }else {
                                            Toast.makeText(AdminActivity.this,"Incorrect Email or Password",Toast.LENGTH_SHORT).show();
                                        }
                                    }else {
                                        Toast.makeText(AdminActivity.this,"Admin Account Not Found!",Toast.LENGTH_SHORT).show();
                                    }
                                }else {
                                    Toast.makeText(AdminActivity.this,"Error",Toast.LENGTH_SHORT).show();
                                }
                            }
                        });


            }
        });
    }
}