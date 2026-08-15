package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.jitu.medicsbiocare.MainActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.Splash;

public class LoginAccountActivity extends AppCompatActivity {

    private EditText signup_email_et,signup_pass_et;
    private Button signup_btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login_accout);

        signup_btn = findViewById(R.id.signup_btn);
        signup_email_et = findViewById(R.id.signup_email_et);
        signup_pass_et = findViewById(R.id.signup_pass_et);



        signup_btn.setOnClickListener(v -> {
            String email = signup_email_et.getText().toString().trim();
            String password = signup_pass_et.getText().toString().trim();


            if (TextUtils.isEmpty(email)) {
                signup_email_et.setError("Email is required");
                return;
            }

            if (TextUtils.isEmpty(password)) {
                signup_pass_et.setError("Password is required");
                return;
            }

            loginUser(email, password);
        });






    }

    private void loginUser(String email, String password) {
        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage("Login Account...");
        dialog.setCancelable(false);
        dialog.show();

        FirebaseAuth.getInstance().signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()){
                            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    if (dialog.isShowing()) {
                                        dialog.dismiss();
                                    }

                                    Intent intent = new Intent(LoginAccountActivity.this, Splash.class);
                                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                                    startActivity(intent);
                                    finish();
                                    Toast.makeText(LoginAccountActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();

                                }
                            }, 4000);
                        } else {
                            dialog.dismiss();
                            Toast.makeText(LoginAccountActivity.this, "Authentication Failed: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }


}