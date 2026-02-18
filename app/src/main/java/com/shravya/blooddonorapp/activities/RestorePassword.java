package com.shravya.blooddonorapp.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.shravya.blooddonorapp.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class RestorePassword extends AppCompatActivity {

    Button resetbtn;
    EditText useremail;
    private FirebaseAuth mAuth;
    private ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restore_password);

        // Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Progress Dialog
        pd = new ProgressDialog(this);
        pd.setMessage("Sending reset link...");
        pd.setCancelable(false);

        // Views
        useremail = findViewById(R.id.resetUsingEmail);
        resetbtn = findViewById(R.id.resetPassbtn);

        resetbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final String email = useremail.getText().toString().trim();

                // Validate input
                if (TextUtils.isEmpty(email)) {
                    useremail.setError("Email required!");
                    useremail.requestFocus();
                    return;
                }
                if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    useremail.setError("Enter a valid email!");
                    useremail.requestFocus();
                    return;
                }

                // Show loading
                pd.show();

                // Send password reset email via Firebase
                mAuth.sendPasswordResetEmail(email)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                pd.dismiss();
                                if (task.isSuccessful()) {
                                    Toast.makeText(
                                            RestorePassword.this,
                                            "We have sent an email to '" + email + "'. Please check your inbox.",
                                            Toast.LENGTH_LONG
                                    ).show();

                                    // Go back to login
                                    startActivity(new Intent(getApplicationContext(), LoginActivity.class));
                                    finish();
                                } else {
                                    Toast.makeText(
                                            RestorePassword.this,
                                            "Something went wrong. Please try again later.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                }
                            }
                        });
            }
        });
    }
}
