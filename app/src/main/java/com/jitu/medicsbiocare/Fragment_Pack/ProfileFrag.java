package com.jitu.medicsbiocare.Fragment_Pack;

import static android.content.Context.MODE_PRIVATE;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;




import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import com.jitu.medicsbiocare.ApproveActivity;
import com.jitu.medicsbiocare.OtherActivity.AccountCreateActivity;
import com.jitu.medicsbiocare.OtherActivity.SignUpActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.Splash;
import com.jitu.medicsbiocare.ViewModel_Pack.ApproveViewModel;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileFrag extends Fragment {

    private TextView tvProfileName, tvProfileRole, tvProfileEmail, tvProfileZone, company_regional,company_reporting
            ,countOf_pendingTour;
    private ImageView imgProfile,setting_btn_profile;
    private LinearLayout btnLogout,approve_tour_btn_profile;
    private CardView approve_cardView;
    private ApproveViewModel viewModel;

    String userName,email,role,image_url;
    CircleImageView ivBottomSheetPreview;
    Uri image_UrlG;



    

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container,false);


        

        // 2. XML Views Hooks Binding
        tvProfileName = view.findViewById(R.id.tvProfileName);
        tvProfileRole = view.findViewById(R.id.tvProfileRole);
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail);
        tvProfileZone = view.findViewById(R.id.tvProfileZone);
        company_regional = view.findViewById(R.id.company_regional);
        btnLogout = view.findViewById(R.id.btnLogout);
        imgProfile = view.findViewById(R.id.imgProfile);
        company_reporting = view.findViewById(R.id.company_reporting);
        approve_tour_btn_profile = view.findViewById(R.id.approve_tour_btn_profile);
        approve_cardView = view.findViewById(R.id.approve_cardView);
        countOf_pendingTour = view.findViewById(R.id.countOf_pendingTour);
        setting_btn_profile = view.findViewById(R.id.setting_btn_profile);



        // go to approve activity
        approve_tour_btn_profile.setOnClickListener(v ->{
            startActivity(new Intent(requireActivity(), ApproveActivity.class));
        });






        loadProfileData();
        loadCompany();





        // count approve tour
        viewModel = new ViewModelProvider(this).get(ApproveViewModel.class);
        viewModel.getPendingTour().observe(getViewLifecycleOwner(),tourPlanModels -> {
            if (tourPlanModels != null){
                int countTour = tourPlanModels.size();
                countOf_pendingTour.setText(countTour + " pending requests waiting");
            }
        });










        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLogoutDialog();
            }
        });









        // open setting bottom sheet
        setting_btn_profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSettingBottomSheet();
            }
        });










        return view;
    }










    private void loadProfileData(){

        FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (snapshot.exists()){

                             userName = snapshot.child("userName").getValue(String.class);
                             email = snapshot.child("email").getValue(String.class);
                             role = snapshot.child("role").getValue(String.class);
                             image_url = snapshot.child("image_url").getValue(String.class);


                            tvProfileName.setText(userName);
                            tvProfileEmail.setText(email);

                            if(role != null){

                                if ("mr".equals(role)){
                                    tvProfileRole.setText("MEDICAL REPRESENTATIVE (MPO)");
                                }else {
                                    tvProfileRole.setText("MEDICAL REPRESENTATIVE (" + role.toUpperCase() + ")");
                                }


                                if ("mr".equalsIgnoreCase(role.trim())){
                                    approve_cardView.setVisibility(View.GONE);
                                } else {
                                    approve_cardView.setVisibility(View.VISIBLE);
                                }

                            }



                            if (!"".equals(image_url)){
                                Glide.with(getContext()).load(image_url).into(imgProfile);
                            }
                            else {
                                imgProfile.setImageResource(R.drawable.user_ic);
                            }


                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

    }










    private void loadCompany(){


        FirebaseDatabase.getInstance().getReference("Company")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {


                        if (snapshot.exists()){
                            String regional_manager = snapshot.child("regional_manager").getValue(String.class);
                            String reporting_manager = snapshot.child("reporting_ranager").getValue(String.class);
                            String location = snapshot.child("location").getValue(String.class);

                            tvProfileZone.setText(location);
                            company_regional.setText(regional_manager);
                            company_reporting.setText(reporting_manager);

                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });



    }











    private void openLogoutDialog(){


        Dialog dialog = new Dialog(requireContext());

        dialog.setContentView(R.layout.logout_dialog_layout);

        dialog.getWindow().setBackgroundDrawable(
                new ColorDrawable(Color.TRANSPARENT));

        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);



        MaterialButton yes_btn =
                dialog.findViewById(R.id.yes_btn);

        MaterialButton no_btn =
                dialog.findViewById(R.id.no_btn);




        // Cancel Logout

        no_btn.setOnClickListener(v1 -> {

            dialog.dismiss();

        });






        yes_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                signOut();
            }
        });



    dialog.show();


    }









    private void signOut(){
        ProgressDialog dialog = new ProgressDialog(getContext());
        dialog.setTitle("Please Wait...");
        dialog.setMessage("Sign out Account...");
        dialog.setCancelable(false);
        dialog.show();

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                FirebaseAuth.getInstance().signOut();

                if (dialog.isShowing()) {
                    dialog.dismiss();
                }

                Intent intent = new Intent(requireActivity(), Splash.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);

                if (getActivity() != null) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        getActivity().overrideActivityTransition(
                                android.app.Activity.OVERRIDE_TRANSITION_OPEN,
                                R.anim.slide_in_left,
                                R.anim.slide_out_right
                        );
                    } else {

                        getActivity().overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    }
                }
            }
        }, 4000);
    }











    private void openSettingBottomSheet(){

        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(getContext());

        View sheetView = LayoutInflater.from(getContext()).inflate(R.layout.layout_settings_bottom_sheet, null);
        bottomSheetDialog.setContentView(sheetView);



        com.google.android.material.switchmaterial.SwitchMaterial switchDarkMode = sheetView.findViewById(R.id.switchDarkMode);
        com.google.android.material.switchmaterial.SwitchMaterial switchNotification = sheetView.findViewById(R.id.switchNotification);
        LinearLayout btnEditProfile = sheetView.findViewById(R.id.btnSettingsEditProfile);
        LinearLayout btnPrivacy = sheetView.findViewById(R.id.btnSettingsPrivacy);


        SharedPreferences sharedPreferences = getContext().getSharedPreferences("AppSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();




        boolean isDarkModeOn = sharedPreferences.getBoolean("DarkMode", false);
        boolean isNotificationOn = sharedPreferences.getBoolean("Notification", true);

        switchDarkMode.setChecked(isDarkModeOn);
        switchNotification.setChecked(isNotificationOn);




        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(@NonNull CompoundButton buttonView, boolean isChecked) {


                boolean currentSaveState = sharedPreferences.getBoolean("DarkMode",false);
                if (isChecked == currentSaveState){
                    return;
                }

                bottomSheetDialog.dismiss();


                new androidx.appcompat.app.AlertDialog.Builder(getContext())
                        .setTitle(isChecked ? "Enable Dark Mode?" : "Disable Dark Mode?")
                        .setMessage(isChecked ?
                                "Are you sure you want to switch to Dark Mode? The app layout will adapt a darker theme." :
                                "Are you sure you want to switch to Light Mode?")
                        .setIcon(android.R.drawable.ic_dialog_info)
                        .setCancelable(false)

                        .setPositiveButton("Yes", (dialog, which) -> {
                            editor.putBoolean("DarkMode", isChecked);
                            editor.apply();

                            if (isChecked) {
                                Toast.makeText(getContext(), "Dark Mode Enabled", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(getContext(), "Light Mode Enabled", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> {
                            dialog.dismiss();
                            switchDarkMode.setChecked(currentSaveState);

                        })
                        .show();



            }
        });








        btnEditProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                openEditBottomSheet();

            }
        });












        btnPrivacy.setOnClickListener(v1 -> {
            bottomSheetDialog.dismiss();

            String privacyUrl = "https://doc-hosting.flycricket.io/medicebiocare-privacy-policy/a8573670-9da7-447c-900d-76515f1e91a5/privacy";

            try {
                android.content.Intent browserIntent = new android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(privacyUrl)
                );
                getContext().startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "No browser found to open link!", Toast.LENGTH_SHORT).show();
            }
        });









        // account create
        LinearLayout create_new_account_btn = sheetView.findViewById(R.id.create_new_account_btn);
        create_new_account_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if ("manager".equalsIgnoreCase(role)){
                    FirebaseAuth.getInstance().signOut();
                    bottomSheetDialog.dismiss();
                    Intent intent = new Intent(requireActivity(), SignUpActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                }
                else {
                    bottomSheetDialog.dismiss();
                    Toast.makeText(getContext(), "For Manager ", Toast.LENGTH_SHORT).show();
                }

            }
        });






        bottomSheetDialog.show();




    }








    



    private void openEditBottomSheet(){

        com.google.android.material.bottomsheet.BottomSheetDialog editProfileSheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(getContext());

        View editView = LayoutInflater.from(getContext()).inflate(R.layout.layout_edit_profile_bottom_sheet, null);
        editProfileSheet.setContentView(editView);


        ivBottomSheetPreview = editView.findViewById(R.id.profile_imageImage);
        com.google.android.material.card.MaterialCardView btnChooseImage = editView.findViewById(R.id.btnChooseImage);
        EditText etEditProfileName = editView.findViewById(R.id.etEditProfileName);
        EditText etEditProfileEmail = editView.findViewById(R.id.etEditProfileEmail);
        android.widget.Button btnUpdateProfile = editView.findViewById(R.id.btnUpdateProfile);




        if (!"".equals(image_url)){
            Glide.with(getContext()).load(image_url).into(ivBottomSheetPreview);
        }
        else {
            ivBottomSheetPreview.setImageResource(R.drawable.user_ic);
        }


        etEditProfileName.setText(userName);
        etEditProfileEmail.setText(email);


        ivBottomSheetPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                galleryLauncher.launch("image/*");
            }
        });








        // upload image kit
        btnUpdateProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                editProfileSheet.dismiss();
                imageKitToUploadImage(etEditProfileName,etEditProfileEmail);
            }
        });














        editProfileSheet.show();

    }








    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            image_UrlG = uri;
                            ivBottomSheetPreview.setImageURI(uri);
                        }
                    }
            );






    private void imageKitToUploadImage(EditText etEditProfileName, EditText etEditProfileEmail) {

        String name = etEditProfileName.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etEditProfileName.setError("Name required");
            return;
        }

        ProgressDialog progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Updating profile... Please wait.");
        progressDialog.setCancelable(false);
        progressDialog.show();

        if (image_UrlG != null) {

            MediaManager.get().upload(image_UrlG)
                    .option("image", "user_profiles").callback(
                            new UploadCallback() {
                                @Override
                                public void onStart(String requestId) {}

                                @Override
                                public void onProgress(String requestId, long bytes, long totalBytes) {}

                                @Override
                                public void onSuccess(String requestId, Map resultData) {

                                    String imageUrl = (String) resultData.get("secure_url");
                                    updateProfile(name,imageUrl,progressDialog);

                                }

                                @Override
                                public void onError(String requestId, ErrorInfo error) {
                                    progressDialog.dismiss();

                                    Log.d("CLOUDINARY_ERROR", error.getDescription());
                                    Toast.makeText(getContext(), error.getDescription(), Toast.LENGTH_LONG).show();                                }

                                @Override
                                public void onReschedule(String requestId, ErrorInfo error) {

                                }
                            }
                    ).dispatch();





        }
        else {
            updateProfile(name,image_url,progressDialog);
        }
    }












    private void updateProfile(String name, String imageUrl,ProgressDialog dialog){


        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        HashMap<String, Object> map = new HashMap<>();
        map.put("userName", name);
        map.put("image_url", imageUrl);


        FirebaseDatabase.getInstance().getReference("User").child(uid)
                .updateChildren(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        if (task.isSuccessful()){
                            dialog.dismiss();
                            Toast.makeText(getContext(), "Profile Updated", Toast.LENGTH_SHORT).show();
                        }
                        else {
                            Toast.makeText(getContext(), "Profile Updated Error!", Toast.LENGTH_SHORT).show();
                        }

                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        dialog.dismiss();
                        Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });




    }













}