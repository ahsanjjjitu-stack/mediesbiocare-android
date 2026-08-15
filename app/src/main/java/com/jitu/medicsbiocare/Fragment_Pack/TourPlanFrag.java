package com.jitu.medicsbiocare.Fragment_Pack;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Adapter_Pack.Calender_Adapter;
import com.jitu.medicsbiocare.Adapter_Pack.TourPlanAdapter;
import com.jitu.medicsbiocare.Model_Pack.DateModel;
import com.jitu.medicsbiocare.OtherActivity.TourPlanEditActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.MTourViewModel;
import com.jitu.medicsbiocare.ViewModel_Pack.TourPlanViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import de.hdodenhof.circleimageview.CircleImageView;

public class TourPlanFrag extends Fragment {

    private FloatingActionButton tour_plan_add_btn;
    private RecyclerView rvDateFilter;
    private Calender_Adapter dateAdapter;
    private List<DateModel> dateList;
    private String selectedDateKey;




    private RecyclerView rvTourPlans;
    private TextView tvEmptyTourPlans,mrName_tourPlan,mr_email_tourPlan;
    private CircleImageView profileTourPlan;
    private TourPlanAdapter tourPlanAdapter;
    private TourPlanViewModel viewModel;







    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tour_plan, container, false);


        // go to tour edit activity
        tour_plan_add_btn = view.findViewById(R.id.tour_plan_add_btn);
        rvDateFilter = view.findViewById(R.id.rvDateFilter);
        rvTourPlans = view.findViewById(R.id.rvTourPlans);
        tvEmptyTourPlans = view.findViewById(R.id.tvEmptyTourPlans);
        mrName_tourPlan = view.findViewById(R.id.mrName_tourPlan);
        mr_email_tourPlan = view.findViewById(R.id.mr_email_tourPlan);
        profileTourPlan = view.findViewById(R.id.profileTourPlan);


                loadProfileDetails();



        tour_plan_add_btn.setOnClickListener(v -> {
            Intent intent = new Intent(requireActivity(), TourPlanEditActivity.class);
            startActivity(intent);
        });





        rvTourPlans.setLayoutManager(new LinearLayoutManager(getContext()));
        tourPlanAdapter = new TourPlanAdapter();
        rvTourPlans.setAdapter(tourPlanAdapter);



        viewModel = new ViewModelProvider(this).get(TourPlanViewModel.class);
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            viewModel.setUserId(FirebaseAuth.getInstance().getCurrentUser().getUid());
        }







        viewModel.getTourPlans().observe(getViewLifecycleOwner(), plans -> {
            if (plans != null && !plans.isEmpty()) {
                tvEmptyTourPlans.setVisibility(View.GONE);
                rvTourPlans.setVisibility(View.VISIBLE);
                Log.d("DEBUG_TAG", "Fragment received plans. List size: " + plans.size());
                tourPlanAdapter.setTourList(plans);
            }
            else {
                rvTourPlans.setVisibility(View.GONE);
                tvEmptyTourPlans.setVisibility(View.VISIBLE);

            }

        });






        rvDateFilter.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        generateCurrentMonthDates();

        dateAdapter = new Calender_Adapter(getContext(), dateList, new Calender_Adapter.OnDateClickListener() {
            @Override
            public void onDateClick(DateModel dateModel) {
                selectedDateKey = dateModel.getFullDateString();
                viewModel.setDateFilter(selectedDateKey);
            }
        });
        rvDateFilter.setAdapter(dateAdapter);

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

            rvDateFilter.scrollToPosition(todayPosition);

            viewModel.setDateFilter(dateList.get(todayPosition).getFullDateString());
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
