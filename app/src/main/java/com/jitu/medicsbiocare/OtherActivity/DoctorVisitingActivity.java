package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DoctorVisitingActivity extends AppCompatActivity {
    TourPlanModel model;
    private ImageView btnBack;
    private TextView tvDetailsDocName, tvDetailsHospitalName, tvSelectedTime;
    private LinearLayout layoutTimePicker;
    private CheckBox cbPromoMehurica, cbPromoTaylo, cbPromoMedi;
    private CheckBox cbSampleMehurica, cbSampleTaylo, cbSampleMedi;
    private EditText etAccompaniedBy, etDoctorRemarks;
    private AppCompatButton btnSubmitVisit;

    private int selectedHour;
    private int selectedMinute;

    DoctorVisitModel doctorVisitModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_visiting);

        // find views
        btnBack = findViewById(R.id.btnBack);
        tvDetailsDocName = findViewById(R.id.tvDetailsDocName);
        tvDetailsHospitalName = findViewById(R.id.tvDetailsHospitalName);
        layoutTimePicker = findViewById(R.id.layoutTimePicker);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);

        cbPromoMehurica = findViewById(R.id.cbPromoMehurica);
        cbPromoTaylo = findViewById(R.id.cbPromoTaylo);
        cbPromoMedi = findViewById(R.id.cbPromoMedi);

        cbSampleMehurica = findViewById(R.id.cbSampleMehurica);
        cbSampleTaylo = findViewById(R.id.cbSampleTaylo);
        cbSampleMedi = findViewById(R.id.cbSampleMedi);

        etAccompaniedBy = findViewById(R.id.etAccompaniedBy);
        etDoctorRemarks = findViewById(R.id.etDoctorRemarks);
        btnSubmitVisit = findViewById(R.id.btnSubmitVisit);

        // back click
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        doctorVisitModel = (DoctorVisitModel) getIntent().getSerializableExtra("doctorModel");
        model = (TourPlanModel) getIntent().getSerializableExtra("model");


        if (doctorVisitModel != null) {

            btnSubmitVisit.setText("Update Report");

            tvDetailsDocName.setText(doctorVisitModel.getDoctorName());
            tvDetailsHospitalName.setText(doctorVisitModel.getHospitalName());
            tvSelectedTime.setText(doctorVisitModel.getVisitTime());
            etDoctorRemarks.setText(doctorVisitModel.getDoctorRemarks());
            etAccompaniedBy.setText(doctorVisitModel.getAccompaniedBy());


            if (doctorVisitModel.getProductsPromoted() != null) {
                Map<String, Boolean> promo = doctorVisitModel.getProductsPromoted();
                cbPromoMehurica.setChecked(promo.containsKey("Mehurica") && Boolean.TRUE.equals(promo.get("Mehurica")));
                cbPromoTaylo.setChecked(promo.containsKey("Taylo-D3") && Boolean.TRUE.equals(promo.get("Taylo-D3")));
                cbPromoMedi.setChecked(promo.containsKey("Medi Joint") && Boolean.TRUE.equals(promo.get("Medi Joint")));
            }


            if (doctorVisitModel.getSamplesGiven() != null) {
                Map<String, Boolean> samples = doctorVisitModel.getSamplesGiven();
                cbSampleMehurica.setChecked(samples.containsKey("Mehurica") && Boolean.TRUE.equals(samples.get("Mehurica")));
                cbSampleTaylo.setChecked(samples.containsKey("Taylo-D3") && Boolean.TRUE.equals(samples.get("Taylo-D3")));
                cbSampleMedi.setChecked(samples.containsKey("Medi Joint") && Boolean.TRUE.equals(samples.get("Medi Joint")));
            }

        } else if (model != null) {

            tvDetailsDocName.setText(model.getDoctorName());
            tvDetailsHospitalName.setText(model.getHospitalName());
        } else {
            Toast.makeText(this, "No data found!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        setUpCurrentTime();
        layoutTimePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker();
            }
        });

        btnSubmitVisit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dataSubmit();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        Window window = getWindow();
        window.setStatusBarColor(getColor(R.color.appColor));
        window.setNavigationBarColor(Color.WHITE);

        WindowInsetsControllerCompat insets =
                new WindowInsetsControllerCompat(window, window.getDecorView());

        insets.setAppearanceLightStatusBars(true);
        insets.setAppearanceLightNavigationBars(true);
    }

    private void setUpCurrentTime() {
        Calendar currentCalendar = Calendar.getInstance();
        selectedHour = currentCalendar.get(Calendar.HOUR_OF_DAY);
        selectedMinute = currentCalendar.get(Calendar.MINUTE);

        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        String formattedTime = timeFormat.format(currentCalendar.getTime());

        if (doctorVisitModel == null) {
            tvSelectedTime.setText(formattedTime);
        }
    }

    private void openTimePicker() {
        MaterialTimePicker materialTimePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(selectedHour).setMinute(selectedMinute).setTitleText("Select Tour Time")
                .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK).build();

        materialTimePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedHour = materialTimePicker.getHour();
                selectedMinute = materialTimePicker.getMinute();

                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
                calendar.set(Calendar.MINUTE, selectedMinute);

                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                String selectedTimeStr = timeFormat.format(calendar.getTime());

                tvSelectedTime.setText(selectedTimeStr);
            }
        });

        materialTimePicker.show(getSupportFragmentManager(), "MATERIAL_TIME_PICKER");
    }

    private void dataSubmit() {
        String visitTime = tvSelectedTime.getText().toString().trim();
        String accompaniedBy = etAccompaniedBy.getText().toString().trim();
        String doctorRemarks = etDoctorRemarks.getText().toString().trim();

        if (accompaniedBy.isEmpty()) {
            etAccompaniedBy.setError("Accompanied by is required!");
            etAccompaniedBy.requestFocus();
            return;
        }

        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage(doctorVisitModel != null ? "Updating Report..." : "Submitting TourPlans...");
        dialog.setCancelable(false);
        dialog.show();

        HashMap<String, Boolean> productsPromotedMap = new HashMap<>();
        productsPromotedMap.put("Mehurica", cbPromoMehurica.isChecked());
        productsPromotedMap.put("Taylo-D3", cbPromoTaylo.isChecked());
        productsPromotedMap.put("Medi Joint", cbPromoMedi.isChecked());

        HashMap<String, Boolean> samplesGivenMap = new HashMap<>();
        samplesGivenMap.put("Mehurica", cbSampleMehurica.isChecked());
        samplesGivenMap.put("Taylo-D3", cbSampleTaylo.isChecked());
        samplesGivenMap.put("Medi Joint", cbSampleMedi.isChecked());

        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        String todayDateKey = sdf.format(new Date());

        DatabaseReference visitRef = FirebaseDatabase.getInstance().getReference("DoctorVisits")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(todayDateKey);

        String doctorName = "";
        String hospitalName = "";
        String area = "";
        String planKey = "";
        String status = "Unchecked";


        if (doctorVisitModel != null) {
            doctorName = doctorVisitModel.getDoctorName();
            hospitalName = doctorVisitModel.getHospitalName();
            area = doctorVisitModel.getArea();
            planKey = doctorVisitModel.getPlanKey();
            status = doctorVisitModel.getStatus();
        } else {
            doctorName = model.getDoctorName();
            hospitalName = model.getHospitalName();
            area = model.getArea();
            planKey = model.getPlanKey();
        }

        HashMap<String, Object> finalVisitData = new HashMap<>();
        finalVisitData.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        finalVisitData.put("planKey", planKey);
        finalVisitData.put("doctorName", doctorName);
        finalVisitData.put("hospitalName", hospitalName);
        finalVisitData.put("area", area);
        finalVisitData.put("visitTime", visitTime);
        finalVisitData.put("productsPromoted", productsPromotedMap);
        finalVisitData.put("samplesGiven", samplesGivenMap);
        finalVisitData.put("accompaniedBy", accompaniedBy);
        finalVisitData.put("doctorRemarks", doctorRemarks);
        finalVisitData.put("status", status);
        finalVisitData.put("timestamp", System.currentTimeMillis());
        finalVisitData.put("dateKey",todayDateKey);

        visitRef.child(planKey).setValue(finalVisitData).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                dialog.dismiss();
                if (task.isSuccessful()) {
                    Toast.makeText(DoctorVisitingActivity.this, "Success!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DoctorVisitingActivity.this, "Failed to submit!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}


























/*


package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DoctorVisitingActivity extends AppCompatActivity {
    TourPlanModel model;
    private ImageView btnBack;
    private TextView tvDetailsDocName,tvDetailsHospitalName,tvSelectedTime;
    private LinearLayout layoutTimePicker;
    private CheckBox cbPromoMehurica, cbPromoTaylo, cbPromoMedi;
    private CheckBox cbSampleMehurica, cbSampleTaylo, cbSampleMedi;
    private EditText etAccompaniedBy, etDoctorRemarks;
    private AppCompatButton btnSubmitVisit;


    private int selectedHour;
    private int selectedMinute;


    DoctorVisitModel doctorVisitModel;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_doctor_visiting);




        // find
        btnBack = findViewById(R.id.btnBack);
        tvDetailsDocName = findViewById(R.id.tvDetailsDocName);
        tvDetailsHospitalName = findViewById(R.id.tvDetailsHospitalName);
        layoutTimePicker = findViewById(R.id.layoutTimePicker);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);

        cbPromoMehurica = findViewById(R.id.cbPromoMehurica);
        cbPromoTaylo = findViewById(R.id.cbPromoTaylo);
        cbPromoMedi = findViewById(R.id.cbPromoMedi);

        cbSampleMehurica = findViewById(R.id.cbSampleMehurica);
        cbSampleTaylo = findViewById(R.id.cbSampleTaylo);
        cbSampleMedi = findViewById(R.id.cbSampleMedi);

        etAccompaniedBy = findViewById(R.id.etAccompaniedBy);
        etDoctorRemarks = findViewById(R.id.etDoctorRemarks);
        btnSubmitVisit = findViewById(R.id.btnSubmitVisit);


        // back
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });





        doctorVisitModel = (DoctorVisitModel) getIntent().getSerializableExtra("doctorModel");

        if (doctorVisitModel != null){

            btnSubmitVisit.setText("Update Report");


            tvDetailsDocName.setText(doctorVisitModel.getDoctorName());
            tvDetailsHospitalName.setText(doctorVisitModel.getHospitalName());
            tvSelectedTime.setText(doctorVisitModel.getVisitTime());

                etDoctorRemarks.setText(doctorVisitModel.getDoctorRemarks());






            if (doctorVisitModel.getProductsPromoted() != null) {
                Map<String, Boolean> promo = doctorVisitModel.getProductsPromoted();

                cbPromoMehurica.setChecked(promo.containsKey("Mehurica") && Boolean.TRUE.equals(promo.get("Mehurica")));
                cbPromoTaylo.setChecked(promo.containsKey("Taylo-D3") && Boolean.TRUE.equals(promo.get("Taylo-D3")));
                cbPromoMedi.setChecked(promo.containsKey("Medi Joint") && Boolean.TRUE.equals(promo.get("Medi Joint")));
            }




            if (doctorVisitModel.getSamplesGiven() != null) {
                Map<String, Boolean> samples = doctorVisitModel.getSamplesGiven();

                cbSampleMehurica.setChecked(samples.containsKey("Mehurica") && Boolean.TRUE.equals(samples.get("Mehurica")));
                cbSampleTaylo.setChecked(samples.containsKey("Taylo-D3") && Boolean.TRUE.equals(samples.get("Taylo-D3")));
                cbSampleMedi.setChecked(samples.containsKey("Medi Joint") && Boolean.TRUE.equals(samples.get("Medi Joint")));
            }



            etAccompaniedBy.setText(doctorVisitModel.getAccompaniedBy());






        }







        model = (TourPlanModel) getIntent().getSerializableExtra("model");
        if (model == null){
            return;
        }

















        // setup model class
        tvDetailsDocName.setText(model.getDoctorName());
        tvDetailsHospitalName.setText(model.getHospitalName());




        // open time picker
        setUpCurrentTime();
        layoutTimePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker();
            }
        });











        // click submit btn
        btnSubmitVisit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dataSubmit();
            }
        });














    }



    @Override
    public void onResume() {
        super.onResume();

        Window window = getWindow();
        window.setStatusBarColor(getColor(R.color.appColor));
        window.setNavigationBarColor(Color.WHITE);

        WindowInsetsControllerCompat insets =
                new WindowInsetsControllerCompat(window, window.getDecorView());

        insets.setAppearanceLightStatusBars(true);
        insets.setAppearanceLightNavigationBars(true);
    }









    // select time method
    private void setUpCurrentTime(){

        Calendar currentCalendar = Calendar.getInstance();
        selectedHour = currentCalendar.get(Calendar.HOUR_OF_DAY);
        selectedMinute = currentCalendar.get(Calendar.MINUTE);

        // Format standard string display style matching user requirements "10:00 AM"
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
        String formattedTime = timeFormat.format(currentCalendar.getTime());

        tvSelectedTime.setText(formattedTime);

    }





    private void openTimePicker(){

        MaterialTimePicker materialTimePicker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(selectedHour).setMinute(selectedMinute).setTitleText("Select Tour Time")
                .setInputMode(MaterialTimePicker.INPUT_MODE_CLOCK).build();



        materialTimePicker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                selectedHour = materialTimePicker.getHour();
                selectedMinute = materialTimePicker.getMinute();

                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY,selectedHour);
                calendar.set(Calendar.MINUTE,selectedMinute);

                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                String selectedTimeStr = timeFormat.format(calendar.getTime());

                tvSelectedTime.setText(selectedTimeStr);


            }
        });

        materialTimePicker.show(getSupportFragmentManager(),"MATERIAL_TIME_PICKER");

    }









    private void dataSubmit(){


        String visitTime = tvSelectedTime.getText().toString().trim();
        String accompaniedBy = etAccompaniedBy.getText().toString().trim();
        String doctorRemarks = etDoctorRemarks.getText().toString().trim();

        if (accompaniedBy.isEmpty()) {
            etAccompaniedBy.setError("Doctor's name is required!");
            etAccompaniedBy.requestFocus();
            return;
        }

        if (doctorRemarks.isEmpty()) {
           doctorRemarks = "";
        }


        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage("TourPlans Submit...");
        dialog.setCancelable(false);
        dialog.show();




        HashMap<String, Boolean> productsPromotedMap = new HashMap<>();
        productsPromotedMap.put("Mehurica", cbPromoMehurica.isChecked());
        productsPromotedMap.put("Taylo-D3", cbPromoTaylo.isChecked());
        productsPromotedMap.put("Medi Joint", cbPromoMedi.isChecked());

        HashMap<String, Boolean> samplesGivenMap = new HashMap<>();
        samplesGivenMap.put("Mehurica", cbSampleMehurica.isChecked());
        samplesGivenMap.put("Taylo-D3", cbSampleTaylo.isChecked());
        samplesGivenMap.put("Medi Joint", cbSampleMedi.isChecked());


        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        String todayDateKey = sdf.format(new Date());

        DatabaseReference visitRef = FirebaseDatabase.getInstance().getReference("DoctorVisits")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(todayDateKey);

        String doctorName = "";
        String hospitalName = "";
        String area = "";
        String planKey = "";

        if (doctorVisitModel != null){
            doctorName = doctorVisitModel.getDoctorName();
            hospitalName = doctorVisitModel.getHospitalName();
            area = doctorVisitModel.getArea();
            planKey = doctorVisitModel.getPlanKey();
        }
        else {
            planKey = model.getPlanKey();
            hospitalName = model.getHospitalName();
            area = model.getArea();
            planKey = model.getPlanKey();

        }





        HashMap<String, Object> finalVisitData = new HashMap<>();
        finalVisitData.put("userId", FirebaseAuth.getInstance().getCurrentUser().getUid());
        finalVisitData.put("planKey", planKey);
        finalVisitData.put("doctorName", doctorName);
        finalVisitData.put("hospitalName", hospitalName);
        finalVisitData.put("area", area);
        finalVisitData.put("visitTime", visitTime);
        finalVisitData.put("productsPromoted", productsPromotedMap);
        finalVisitData.put("samplesGiven", samplesGivenMap);
        finalVisitData.put("accompaniedBy", accompaniedBy.isEmpty() ? "Self" : accompaniedBy);
        finalVisitData.put("doctorRemarks", doctorRemarks);
        finalVisitData.put("status", "Unchecked");
        finalVisitData.put("timestamp", System.currentTimeMillis());




        visitRef.child(planKey).setValue(finalVisitData).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {

                if (task.isSuccessful()){
                    dialog.dismiss();
                    finish();
                }

            }
        });


    }












}

 */