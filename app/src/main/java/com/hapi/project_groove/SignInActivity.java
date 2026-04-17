package com.hapi.project_groove;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.hapi.project_groove.util.IntentUtil;
import com.hapi.project_groove.util.StatusBarUtil;

public class SignInActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.addProduct), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        StatusBarUtil.setStatusBarColor(this, getResources().getColor(R.color.color1));

        mAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences("LoginSession", MODE_PRIVATE);

        EditText textEmail = findViewById(R.id.lemail);
        EditText textPassword = findViewById(R.id.lpassword);

        // Pre-fill saved email and password
        String savedEmail = sharedPreferences.getString("email", "");
        String savedPassword = sharedPreferences.getString("password", "");
        textEmail.setText(savedEmail);
        textPassword.setText(savedPassword);

        Button signInButton = findViewById(R.id.button2);
        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email = textEmail.getText().toString();
                String password = textPassword.getText().toString();

                if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(SignInActivity.this, "Enter a Valid Email Address", Toast.LENGTH_LONG).show();
                    return;
                }
                if (password.isEmpty() || password.length() < 6) {
                    Toast.makeText(SignInActivity.this, "Password must be at least 6 characters", Toast.LENGTH_LONG).show();
                    return;
                }

                // Sign in with Firebase Authentication
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                            @Override
                            public void onComplete(@NonNull Task<AuthResult> task) {
                                if (task.isSuccessful()) {
                                    // Save login details
                                    sharedPreferences.edit().putString("email", email).apply();
                                    sharedPreferences.edit().putString("password", password).apply();

                                    // Redirect to Home
                                    IntentUtil.startActivity(SignInActivity.this, HomeActivity.class);
                                    finish();
                                } else {
                                    Toast.makeText(SignInActivity.this, "Authentication Failed!", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });

        Button signUpButton = findViewById(R.id.button3);
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                IntentUtil.startActivity(SignInActivity.this, SignUpActivity.class);
            }
        });
    }
}
