package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.TimeZone;

public class TourPlanEditActivity extends AppCompatActivity {

    // date, time select variable code
    private LinearLayout layoutDatePicker, layoutTimePicker;
    private TextView tvSelectedDate, tvSelectedTime;
    private ImageView btnBack;
    private long selectedDateTimestamp = System.currentTimeMillis();
    private int selectedHour;
    private int selectedMinute;


    // Top edit text and spinner declarations
    private EditText etHospitalName, etDoctorName;
    private Spinner spinnerDoctorVisit, spinnerStatus, spinnerArea;


    // submit button
    private Button btnSubmit;

    TourPlanModel model;
    String planKey;



    String[] areaOptions = {"Bhurungamari", "Nageshori", "FullBari", "Kurigram", "Kochakata", "Rangpur", "Lalmoni", "Dhaka"};
    String[] visitOptions = {"Morning Session", "Evening Session", "Regular Round"};
    String[] statusOptions = {"PENDING","COMPLETED"};


    String userId;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tour_plan_edit);


        model = (TourPlanModel) getIntent().getSerializableExtra("model");


        // date select code
        layoutDatePicker = findViewById(R.id.layoutDatePicker);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        btnBack = findViewById(R.id.btnBack);



        // Bind Time Components
        layoutTimePicker = findViewById(R.id.layoutTimePicker);
        tvSelectedTime = findViewById(R.id.tvSelectedTime);

        // edit text and spinner code
        spinnerArea = findViewById(R.id.spinnerArea);
        etHospitalName = findViewById(R.id.etHospitalName);
        spinnerDoctorVisit = findViewById(R.id.spinnerDoctorVisit);
        spinnerStatus = findViewById(R.id.spinnerStatus);

        // submit button code

        etHospitalName = findViewById(R.id.etHospitalName);
        etDoctorName = findViewById(R.id.etDoctorName);
        btnSubmit = findViewById(R.id.btnSubmit);














        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });













        setUpTodayDate();


        layoutDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDatePicker();
            }
        });




        setUpCurrentTime();


        layoutTimePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTimePicker();
            }
        });








        // area spinner code
        ArrayAdapter<String> areaAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, areaOptions);
        spinnerArea.setAdapter(areaAdapter);
        // doctor visit spinner
        ArrayAdapter<String> visitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, visitOptions);
        spinnerDoctorVisit.setAdapter(visitAdapter);
        // doctor status spinner
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusOptions);
        spinnerStatus.setAdapter(statusAdapter);










        if (model != null){



            etDoctorName.setText(model.getDoctorName());
            etHospitalName.setText(model.getHospitalName());
            tvSelectedDate.setText(model.getTour_date());
            tvSelectedTime.setText(model.getTour_time());

            spinnerArea.setSelection(getSpinnerPosition(areaOptions, model.getArea()));
            spinnerDoctorVisit.setSelection(getSpinnerPosition(visitOptions, model.getVisitType()));
            spinnerStatus.setSelection(getSpinnerPosition(statusOptions, model.getStatus()));

            btnSubmit.setText("Update Plan");




        }












        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processAndSubmitTourPlan();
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




    private int getSpinnerPosition(String[] options, String value) {
        if (value == null) return 0;
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(value)) {
                return i;
            }
        }
        return 0;
    }




    // select date method
    private void setUpTodayDate(){
        Calendar currentCalender = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM", Locale.getDefault());
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formatDate = dateFormat.format(currentCalender.getTime());
        tvSelectedDate.setText(formatDate);
        selectedDateTimestamp = currentCalender.getTimeInMillis();
    }


    
    
    private void openDatePicker(){

        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select Tour Date");
        builder.setSelection(selectedDateTimestamp);


      //  builder.setTheme(R.style.CustomTimePickerTheme);


        final MaterialDatePicker<Long> materialDatePicker = builder.build();


        materialDatePicker.addOnPositiveButtonClickListener( selection ->{

            selectedDateTimestamp = selection;

            Calendar utcCalender = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utcCalender.setTimeInMillis(selection);

            SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM", Locale.getDefault());
            dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            String selectedTimeStar = dateFormat.format(utcCalender.getTime());

            tvSelectedDate.setText(selectedTimeStar);

        });

        materialDatePicker.show(getSupportFragmentManager(),"MATERIAL_DATE_PICKER");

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

    
    
    
    

















    // add tour plan
    private void processAndSubmitTourPlan(){



            // Step A: Input check/Validation
            String docName = etDoctorName.getText().toString().trim();
            String hospitalName = etHospitalName.getText().toString().trim();
            String selectedDate = tvSelectedDate.getText().toString();
            String selectedTime = tvSelectedTime.getText().toString();
            String selectedArea = spinnerArea.getSelectedItem().toString();
            String visitType = spinnerDoctorVisit.getSelectedItem().toString();

            if (docName.isEmpty()) {
                etDoctorName.setError("Doctor's name is required!");
                etDoctorName.requestFocus();
                return;
            }

            if (hospitalName.isEmpty()) {
                etHospitalName.setError("Hospital name is required!");
                etHospitalName.requestFocus();
                return;
            }


        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage("TourPlans Submit...");
        dialog.setCancelable(false);
        dialog.show();







        if (model != null){
            userId = model.getUserId();
        }
        else {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }





        DatabaseReference mDatabase = FirebaseDatabase.getInstance().getReference("TourPlans")
                .child(userId);

        if (model != null){
            planKey = model.getPlanKey();
        }
        else {
            planKey = mDatabase.push().getKey();
        }

        HashMap<String, Object> tourPlanMap = new HashMap<>();
        tourPlanMap.put("userId", userId);
        tourPlanMap.put("planKey",planKey);
        tourPlanMap.put("tour_date", selectedDate);
        tourPlanMap.put("tour_time", selectedTime);
        tourPlanMap.put("area", selectedArea);
        tourPlanMap.put("doctorName", docName);
        tourPlanMap.put("hospitalName", hospitalName);
        tourPlanMap.put("visitType", visitType);
        tourPlanMap.put("status", "PENDING");
        tourPlanMap.put("time", System.currentTimeMillis());


        mDatabase.child(selectedDate).child(planKey).setValue(tourPlanMap).addOnCompleteListener(new OnCompleteListener<Void>() {
            @Override
            public void onComplete(@NonNull Task<Void> task) {
                if (task.isSuccessful()){
                    dialog.dismiss();
                    showSuccessToast(TourPlanEditActivity.this, "Success");
                    finish();
                }
            }
        });












        }










    public void showSuccessToast(AppCompatActivity activity, String message) {
        LayoutInflater inflater = activity.getLayoutInflater();
        View layout = inflater.inflate(R.layout.toast_design, activity.findViewById(R.id.toast_text));

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        Toast toast = new Toast(activity.getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);

        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 150);

        toast.setView(layout);

        toast.show();
    }
    







}