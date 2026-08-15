package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.jitu.medicsbiocare.MainActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.Splash;

import java.util.HashMap;

public class SignUpActivity extends AppCompatActivity {

    private ImageView sign_up_back_btn;
    private EditText user_name_et,signup_email_et,signup_pass_et,signUp_confirm_pass_et;
    private Button signup_btn;
    FirebaseAuth auth;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        auth = FirebaseAuth.getInstance();


        // back

        sign_up_back_btn = findViewById(R.id.sign_up_back_btn);
        sign_up_back_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });







        // sign up code
        user_name_et = findViewById(R.id.user_name_et);
        signup_email_et = findViewById(R.id.signup_email_et);
        signup_pass_et = findViewById(R.id.signup_pass_et);
        signUp_confirm_pass_et = findViewById(R.id.signUp_confirm_pass_et);
        signup_btn = findViewById(R.id.signup_btn);



        signup_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String user_name = user_name_et.getText().toString();
                String email = signup_email_et.getText().toString();
                String pass = signup_pass_et.getText().toString();
                String conFirm_pass = signUp_confirm_pass_et.getText().toString();


                if (user_name.isEmpty()){
                    user_name_et.setError("input your name");
                }

                    if (email.isEmpty()){
                        signup_email_et.setError("input your email");
                    }


                if (pass.isEmpty()){
                    signup_pass_et.setError("input your password");
                }


                if (conFirm_pass.isEmpty()){
                    signUp_confirm_pass_et.setError("input your password");
                }


                if (!pass.equals(conFirm_pass)){
                    signUp_confirm_pass_et.setError("Confirm password");
                }



                createAccount(user_name,email,pass,conFirm_pass);



            }
        });




    }






    private void createAccount(String user_name, String email, String pass, String conFirm_pass){


        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage("Creating Account...");
        dialog.setCancelable(false);
        dialog.show();

        auth.createUserWithEmailAndPassword(email,pass)
                .addOnCompleteListener(task -> {

                    signup_btn.setEnabled(true);

                    if(task.isSuccessful()){

                      saveUserDetails(user_name,email,dialog);

                    }else{

                        Toast.makeText(this,
                                task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();

                    }

                });



    }




    private void saveUserDetails(String user_name, String email, ProgressDialog dialog){


        DatabaseReference userRef = FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid());
        double target = 0.0;


        HashMap<String,Object> map = new HashMap<>();

        map.put("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());
        map.put("userName",user_name);
        map.put("email",email);
        map.put("role","mr");
        map.put("time",System.currentTimeMillis());
        map.put("image_url","");
        map.put("target",target);


        userRef.setValue(map).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()){
                    
                    dialog.dismiss();
                    Intent intent = new Intent(SignUpActivity.this, Splash.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();

                }


            }
        });






    }








}