package com.jitu.medicsbiocare.Fragment_Pack;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Adapter_Pack.ReportingDoctorAdapter;
import com.jitu.medicsbiocare.Adapter_Pack.SubmittedDoctorAdapter;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.SubmitViewModel;
import com.jitu.medicsbiocare.ViewModel_Pack.TourPlanViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class ReportingFrag extends Fragment {

    private TextView mrName_tourPlan,mr_email_tourPlan,textView,textView2;
    private CircleImageView profileTourPlan;
    private ReportingDoctorAdapter reportingDoctorAdapter;
    private TourPlanViewModel tourPlanViewModel;
    private final List<TourPlanModel> approvedDoctorList = new ArrayList<>();
    private final List<String> submitPlanKey = new ArrayList<>();
    private RecyclerView doctorList_recyclerView,complete_visit_recyclerView;
    private String currentUid;
    private SubmittedDoctorAdapter submittedDoctorAdapter;
    SubmitViewModel submitViewModel;
    private LinearLayout layoutAllTasksCompleted,layoutNoTourPlan,layoutNoSubmittedVisits;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reporting, container, false);




        mrName_tourPlan = view.findViewById(R.id.mrName_tourPlan);
        mr_email_tourPlan = view.findViewById(R.id.mr_email_tourPlan);
        profileTourPlan = view.findViewById(R.id.profileTourPlan);
        layoutAllTasksCompleted = view.findViewById(R.id.layoutAllTasksCompleted);
        textView = view.findViewById(R.id.textView);
        textView2 = view.findViewById(R.id.textView2);
        layoutNoTourPlan = view.findViewById(R.id.layoutNoTourPlan);
        layoutNoSubmittedVisits = view.findViewById(R.id.layoutNoSubmittedVisits);

        loadProfileDetails();







        tourPlanViewModel = new ViewModelProvider(this).get(TourPlanViewModel.class);
        doctorList_recyclerView = view.findViewById(R.id.doctorList_recyclerView);
        doctorList_recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        tourPlanViewModel.setUserId(currentUid);

        java.text.SimpleDateFormat tourPlanSdf = new java.text.SimpleDateFormat("EEE, dd MMM", Locale.US);
        String tourPlanDateStr = tourPlanSdf.format(new java.util.Date());
        tourPlanViewModel.setDateFilter(tourPlanDateStr);

        java.text.SimpleDateFormat firebaseSdf = new java.text.SimpleDateFormat("dd-MM-yyyy", Locale.US);
        String firebaseDateStr = firebaseSdf.format(new java.util.Date());

        fetchSubmittedVisitsAndLoadDoctors(firebaseDateStr);

        setupTourPlanObserver();







        // complete date
        submitViewModel = new ViewModelProvider(this).get(SubmitViewModel.class);
        complete_visit_recyclerView = view.findViewById(R.id.complete_visit_recyclerView);
        complete_visit_recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        submitViewModel.setUserId(currentUid);
        submitViewModel.setDateKey(firebaseDateStr);
        submitViewModel.getDoctorVisitModels().observe(getViewLifecycleOwner(),doctorVisitModels -> {
            if (doctorVisitModels != null && !doctorVisitModels.isEmpty()){
                submittedDoctorAdapter = new SubmittedDoctorAdapter(doctorVisitModels, getContext());
                complete_visit_recyclerView.setAdapter(submittedDoctorAdapter);
                layoutNoSubmittedVisits.setVisibility(View.GONE);
                textView2.setVisibility(View.VISIBLE);
                complete_visit_recyclerView.setVisibility(View.VISIBLE);
            }
            else {
                textView2.setVisibility(View.GONE);
                complete_visit_recyclerView.setVisibility(View.GONE);
                layoutNoSubmittedVisits.setVisibility(View.VISIBLE);

            }
        });















        return view;
    }

    private void fetchSubmittedVisitsAndLoadDoctors(String firebaseDateStr) {
        FirebaseDatabase.getInstance().getReference("DoctorVisits")
                .child(currentUid)
                .child(firebaseDateStr)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        submitPlanKey.clear();

                        if (snapshot.exists()) {
                            for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                                String planKey = dataSnapshot.getKey();
                                if (planKey != null) {
                                    submitPlanKey.add(planKey);
                                }
                            }
                        }

                        filterAndRefreshList();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    private List<TourPlanModel> allTourPlans = new ArrayList<>();



    private void setupTourPlanObserver() {
        tourPlanViewModel.getTourPlans().observe(getViewLifecycleOwner(), tourPlanModels -> {
            if (tourPlanModels != null) {
                allTourPlans = tourPlanModels;
                filterAndRefreshList();
            }
        });
    }






    /*

    private void filterAndRefreshList() {
        approvedDoctorList.clear();

        for (TourPlanModel model : allTourPlans) {
            if ("APPROVED".equalsIgnoreCase(model.getStatus()) && !submitPlanKey.contains(model.getPlanKey())) {
                approvedDoctorList.add(model);
            }
        }





        if (allTourPlans.isEmpty()) {
            doctorList_recyclerView.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.GONE);
            textView.setVisibility(View.GONE);
            layoutNoTourPlan.setVisibility(View.VISIBLE);
        } else if (approvedDoctorList.isEmpty()) {

            doctorList_recyclerView.setVisibility(View.GONE);
            layoutNoTourPlan.setVisibility(View.GONE);
            textView.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.VISIBLE);



        } else {

            doctorList_recyclerView.setVisibility(View.VISIBLE);
            textView.setVisibility(View.VISIBLE);
            layoutNoTourPlan.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.GONE);

            if (reportingDoctorAdapter == null) {
                reportingDoctorAdapter = new ReportingDoctorAdapter(getContext(), approvedDoctorList);
                doctorList_recyclerView.setAdapter(reportingDoctorAdapter);
            } else {
                reportingDoctorAdapter.notifyDataSetChanged();
            }
        }




    }

     */











    private void filterAndRefreshList() {
        approvedDoctorList.clear();

        int totalApprovedCount = 0;

        for (TourPlanModel model : allTourPlans) {
            if ("APPROVED".equalsIgnoreCase(model.getStatus())) {
                totalApprovedCount++;


                if (!submitPlanKey.contains(model.getPlanKey())) {
                    approvedDoctorList.add(model);
                }
            }
        }

        if (allTourPlans.isEmpty()) {
            doctorList_recyclerView.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.GONE);
            textView.setVisibility(View.GONE);
            layoutNoTourPlan.setVisibility(View.VISIBLE);
        }
        else if (totalApprovedCount == 0) {
            doctorList_recyclerView.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.GONE);
            textView.setVisibility(View.GONE);
            layoutNoTourPlan.setVisibility(View.VISIBLE);
        }

        else if (approvedDoctorList.isEmpty()) {
            doctorList_recyclerView.setVisibility(View.GONE);
            layoutNoTourPlan.setVisibility(View.GONE);
            textView.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.VISIBLE);
        }

        else {
            doctorList_recyclerView.setVisibility(View.VISIBLE);
            textView.setVisibility(View.VISIBLE);
            layoutNoTourPlan.setVisibility(View.GONE);
            layoutAllTasksCompleted.setVisibility(View.GONE);

            if (reportingDoctorAdapter == null) {
                reportingDoctorAdapter = new ReportingDoctorAdapter(getContext(), approvedDoctorList);
                doctorList_recyclerView.setAdapter(reportingDoctorAdapter);
            } else {
                reportingDoctorAdapter.notifyDataSetChanged();
            }
        }
    }



















    private void loadProfileDetails(){

        FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (snapshot.exists()){

                            String userName = snapshot.child("userName").getValue(String.class);
                            String email = snapshot.child("email").getValue(String.class);
                            String image_url = snapshot.child("image_url").getValue(String.class);


                            mrName_tourPlan.setText(userName);
                            mr_email_tourPlan.setText(email);



                            if (!"".equals(image_url)){
                                Glide.with(getContext()).load(image_url).into(profileTourPlan);
                            }
                            else {
                                profileTourPlan.setImageResource(R.drawable.user_ic);
                            }


                        }

                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });

    }












}