package com.jitu.medicsbiocare.Fragment_Pack;

import android.app.DatePickerDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.jitu.medicsbiocare.Adapter_Pack.ReportingDoctorAdapter;
import com.jitu.medicsbiocare.Adapter_Pack.SubmittedDoctorAdapter;
import com.jitu.medicsbiocare.Model_Pack.UserModel;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.AdminReportingViewModel;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;


public class ManagerRSM_ReportingFra extends Fragment {

    private Spinner spinnerMRList;
    private AdminReportingViewModel viewModel;


    private LinearLayout layoutAdminDatePicker, layoutAdminNoData;
    private TextView tvAdminSelectedDate;
    private RecyclerView rvAdminReports;
    private SubmittedDoctorAdapter submittedDoctorAdapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_manager_r_s_m__reporting, container, false);


        spinnerMRList = view.findViewById(R.id.spinnerMRList);

        layoutAdminDatePicker = view.findViewById(R.id.layoutAdminDatePicker);
        layoutAdminNoData = view.findViewById(R.id.layoutAdminNoData);
        tvAdminSelectedDate = view.findViewById(R.id.tvAdminSelectedDate);
        rvAdminReports = view.findViewById(R.id.rvAdminReports);

        rvAdminReports.setLayoutManager(new LinearLayoutManager(getContext()));



        viewModel = new ViewModelProvider(this).get(AdminReportingViewModel.class);



        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
        String todayDate = sdf.format(new Date());
        tvAdminSelectedDate.setText(todayDate);
        viewModel.setDate(todayDate);


        layoutAdminDatePicker.setOnClickListener(v -> openAdminDatePicker());


        viewModel.getMrList().observe(getViewLifecycleOwner(), userModels -> {

            if (userModels != null && !userModels.isEmpty()) {

                ArrayAdapter<UserModel> adapter = new ArrayAdapter<>(getContext(),android.R.layout.simple_spinner_item
                ,userModels);
                spinnerMRList.setAdapter(adapter);

            }
            else {
                Toast.makeText(getContext(), "null", Toast.LENGTH_SHORT).show();
            }

        });






        spinnerMRList.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                UserModel selectedMR = (UserModel) parent.getItemAtPosition(position);
                if (selectedMR != null) {
                    viewModel.setMrId(selectedMR.getUserId());
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });





        viewModel.getDoctorList().observe(getViewLifecycleOwner(), doctorVisitModels -> {

            if (doctorVisitModels != null && !doctorVisitModels.isEmpty()) {

                submittedDoctorAdapter = new SubmittedDoctorAdapter(doctorVisitModels, getContext());
                rvAdminReports.setAdapter(submittedDoctorAdapter);
                rvAdminReports.setVisibility(View.VISIBLE);
                layoutAdminNoData.setVisibility(View.GONE);
            } else {
                rvAdminReports.setVisibility(View.GONE);
                layoutAdminNoData.setVisibility(View.VISIBLE);
            }

        });











        viewModel.triggerFetchMR();






        return view;
    }






    private void openAdminDatePicker() {
        com.google.android.material.datepicker.MaterialDatePicker<Long> materialDatePicker =
                com.google.android.material.datepicker.MaterialDatePicker.Builder.datePicker()
                        .setTitleText("Select Report Date")
                        .setSelection(com.google.android.material.datepicker.MaterialDatePicker.todayInUtcMilliseconds())
                        .setInputMode(com.google.android.material.datepicker.MaterialDatePicker.INPUT_MODE_CALENDAR)
                        .build();

        materialDatePicker.addOnPositiveButtonClickListener(selection -> {
            java.util.Date selectedDate = new java.util.Date(selection);

            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.US);
            String newDateStr = sdf.format(selectedDate);

            tvAdminSelectedDate.setText(newDateStr);

            viewModel.setDate(newDateStr);
        });

        materialDatePicker.show(getChildFragmentManager(), "MATERIAL_DATE_PICKER");
    }









}