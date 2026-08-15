package com.jitu.medicsbiocare.Fragment_Pack;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Adapter_Pack.Calender_Adapter;
import com.jitu.medicsbiocare.Adapter_Pack.TourPlanAdapter;
import com.jitu.medicsbiocare.Model_Pack.DateModel;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.MTourViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;


public class MApproveFrag extends Fragment {

    private RecyclerView rvDateFilter_m,rvTourPlans_m;
    private TextView tvEmptyTourPlans;




    private Calender_Adapter dateAdapter;
    private List<DateModel> dateList;
    private String selectedDateKey;
    private MTourViewModel viewModel;
    private TourPlanAdapter adapter;


    private TextView mrName_tourPlan,mr_email_tourPlan;
    private CircleImageView profileTourPlan;






    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_m_approve, container, false);




        mrName_tourPlan = view.findViewById(R.id.mrName_tourPlan);
        mr_email_tourPlan = view.findViewById(R.id.mr_email_tourPlan);
        profileTourPlan = view.findViewById(R.id.profileTourPlan);


        loadProfileDetails();

        // tour plans code
        rvTourPlans_m = view.findViewById(R.id.rvTourPlans_m);
        tvEmptyTourPlans = view.findViewById(R.id.tvEmptyTourPlans);
        rvTourPlans_m.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TourPlanAdapter();
        rvTourPlans_m.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(MTourViewModel.class);




        viewModel.getMTourPlans().observe(getViewLifecycleOwner(), tourPlanModels -> {

            if (tourPlanModels != null && !tourPlanModels.isEmpty()){
                adapter.setTourList(tourPlanModels);
                rvTourPlans_m.setVisibility(View.VISIBLE);
                tvEmptyTourPlans.setVisibility(View.GONE);
            }
            else {
                rvTourPlans_m.setVisibility(View.GONE);
                tvEmptyTourPlans.setVisibility(View.VISIBLE);
            }

        });









        // calender code
        rvDateFilter_m = view.findViewById(R.id.rvDateFilter_m);





        rvDateFilter_m.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        generateCurrentMonthDates();

        dateAdapter = new Calender_Adapter(getContext(), dateList, new Calender_Adapter.OnDateClickListener() {
            @Override
            public void onDateClick(DateModel dateModel) {
                selectedDateKey = dateModel.getFullDateString();
                viewModel.setDateFilter(selectedDateKey);
            }
        });
        rvDateFilter_m.setAdapter(dateAdapter);

        autoSelectToday();









        return view;
    }








    private void generateCurrentMonthDates() {
        dateList = new ArrayList<>();

        Calendar calendar = Calendar.getInstance();
        int todayDate = calendar.get(Calendar.DAY_OF_MONTH);

        calendar.set(Calendar.DAY_OF_MONTH, 1);

        int totalDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.ENGLISH);      // Fri
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM", Locale.ENGLISH);    // 22 May
        SimpleDateFormat fullDateFormat = new SimpleDateFormat("EEE, dd MMM", Locale.ENGLISH); // Fri, 22, May

        for (int i = 1; i <= totalDaysInMonth; i++) {
            String dayName = dayFormat.format(calendar.getTime());
            String dateNumber = dateFormat.format(calendar.getTime());
            String fullDateString = fullDateFormat.format(calendar.getTime());

            boolean isToday = (i == todayDate);
            dateList.add(new DateModel(dayName, dateNumber, fullDateString, isToday));

            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
    }










    private void autoSelectToday() {
        int todayPosition = 0;
        Calendar calendar = Calendar.getInstance();
        int todayDate = calendar.get(Calendar.DAY_OF_MONTH);

        todayPosition = todayDate - 1;

        if (todayPosition >= 0 && todayPosition < dateList.size()) {
            dateAdapter.setSelectedPosition(todayPosition);

            rvDateFilter_m.scrollToPosition(todayPosition);

            viewModel.setDateFilter(dateList.get(todayPosition).getFullDateString());
        }
    }











    private void loadProfileDetails(){

        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                        if (snapshot.exists() && getContext() != null){

                            String userName = snapshot.child("userName").getValue(String.class);
                            String email = snapshot.child("email").getValue(String.class);
                            String image_url = snapshot.child("image_url").getValue(String.class);

                            mrName_tourPlan.setText(userName != null ? userName : "No Name");
                            mr_email_tourPlan.setText(email != null ? email : "No Email");

                            if (image_url != null && !image_url.trim().isEmpty()){

                                Glide.with(getContext())
                                        .load(image_url)
                                        .into(profileTourPlan);
                            } else {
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