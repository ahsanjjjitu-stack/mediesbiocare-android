package com.jitu.medicsbiocare.Fragment_Pack;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.tabs.TabLayout;
import com.jitu.medicsbiocare.Adapter_Pack.ManagerOrderFlowAdapter;
import com.jitu.medicsbiocare.CommonActivity_Pack.SearchActivity;
import com.jitu.medicsbiocare.Model_Pack.UserModel;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.AdminReportingViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ManagerRSM_OrderFlowFra extends Fragment {
    private Spinner spinnerAdminOrderMR;
    private ImageView btnSearch;
    private NestedScrollView nestedScrollView;
    private LinearLayout btnAdminOrderDatePicker;
    private TextView tvAdminOrderSelectedDate,tvAdminTotalSales,tvAdminPendingMemos,tvAdminActiveMRCount;
    private RecyclerView rvAdminOrderFlow;
    private TabLayout tabLayoutAdminOrder;

    private AdminReportingViewModel viewModel;
    private ManagerOrderFlowAdapter managerOrderFlowAdapter;
    private LinearLayoutManager layoutManager;



    private LinearLayout layoutOrderHistoryContainer;
    private LinearLayout layoutAchievementContainer;






    private ProgressBar yearlyCircularProgress;
    private TextView tvAchievementPercentage, tvAchievedTotalSales, tvTargetAmount, tvTargetTitle;




    private String selectedUserId = "ALL_MR";
    private String selectedDate = "";

    private boolean isLoading = false;
    private boolean isLastPage = false;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_manager_r_s_m__order_flow, container, false);


        spinnerAdminOrderMR = view.findViewById(R.id.spinnerAdminOrderMR);
        btnAdminOrderDatePicker = view.findViewById(R.id.btnAdminOrderDatePicker);
        tvAdminOrderSelectedDate = view.findViewById(R.id.tvAdminOrderSelectedDate);
        rvAdminOrderFlow = view.findViewById(R.id.rvAdminOrderFlow);
        tabLayoutAdminOrder = view.findViewById(R.id.tabLayoutAdminOrder);
        tvAdminTotalSales = view.findViewById(R.id.tvAdminTotalSales);
        tvAdminPendingMemos = view.findViewById(R.id.tvAdminPendingMemos);
        nestedScrollView = view.findViewById(R.id.nestedScrollView);
        tvAdminActiveMRCount = view.findViewById(R.id.tvAdminActiveMRCount);
        btnSearch = view.findViewById(R.id.btnSearch);



        layoutOrderHistoryContainer = view.findViewById(R.id.layoutOrderHistoryContainer);
        layoutAchievementContainer = view.findViewById(R.id.layoutAchievementContainer);




        yearlyCircularProgress = view.findViewById(R.id.yearlyCircularProgress);
        tvAchievementPercentage = view.findViewById(R.id.tvAchievementPercentage);
        tvAchievedTotalSales = view.findViewById(R.id.tvAchievedTotalSales);
        tvTargetAmount = view.findViewById(R.id.tvTargetAmount);
        tvTargetTitle = view.findViewById(R.id.tvTargetTitle);





        btnSearch.setFocusable(false);
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireActivity(), SearchActivity.class));
            }
        });



        layoutManager = new LinearLayoutManager(getContext());
        rvAdminOrderFlow.setLayoutManager(layoutManager);

        viewModel = new ViewModelProvider(this).get(AdminReportingViewModel.class);





        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        selectedDate = sdf.format(new Date());
        tvAdminOrderSelectedDate.setText(selectedDate);
        viewModel.setDate(selectedDate);

        managerOrderFlowAdapter = new ManagerOrderFlowAdapter(new ArrayList<>());
        rvAdminOrderFlow.setAdapter(managerOrderFlowAdapter);










        viewModel.loadGlobalDash();

        viewModel.getGlobalTotalSalesLive().observe(getViewLifecycleOwner(), totalSales -> {
            if (totalSales != null) {
                tvAdminTotalSales.setText(String.format(Locale.US, "৳ %.2f", totalSales));
            }
        });

        viewModel.getGlobalPendingMemosLive().observe(getViewLifecycleOwner(), pendingCount -> {
            if (pendingCount != null) {
                tvAdminPendingMemos.setText(String.valueOf(pendingCount));
            }
        });

        viewModel.getGlobalOnlineMpoCountLive().observe(getViewLifecycleOwner(), onlineCount -> {
            if (onlineCount != null) {
                tvAdminActiveMRCount.setText(String.valueOf(onlineCount));
            }
        });













        viewModel.getMrList().observe(getViewLifecycleOwner(), mrList -> {
            if (mrList != null && !mrList.isEmpty()) {
                ArrayAdapter<UserModel> adapter = new ArrayAdapter<>(getContext(),
                        android.R.layout.simple_spinner_item, mrList);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerAdminOrderMR.setAdapter(adapter);
            }
        });






        spinnerAdminOrderMR.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                UserModel selectedMR = (UserModel) parent.getItemAtPosition(position);
                if (selectedMR != null) {
                    selectedUserId = selectedMR.getUserId();
                    triggerFreshDataLoad();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });





        btnAdminOrderDatePicker.setOnClickListener(v -> openMaterialDatePicker());



        viewModel.getPagedOrdersResult().observe(getViewLifecycleOwner(),orderHistoryModels -> {
            if (orderHistoryModels != null && !orderHistoryModels.isEmpty()) {
                rvAdminOrderFlow.setVisibility(View.VISIBLE);

                managerOrderFlowAdapter.addList(orderHistoryModels);

                updateTopAnalytics();
            } else if (managerOrderFlowAdapter.getItemCount() == 0) {
                rvAdminOrderFlow.setVisibility(View.GONE);
            }
        });








        viewModel.getIsLoadingLive().observe(getViewLifecycleOwner(), loading -> {
            isLoading = loading;
           // adminOrderProgressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        });


        viewModel.getIsLastPageLive().observe(getViewLifecycleOwner(), lastPage -> {
            isLastPage = lastPage;
        });


        viewModel.getErrorLive().observe(getViewLifecycleOwner(), error -> {
            if (error != null) Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_SHORT).show();
        });







        nestedScrollView.setOnScrollChangeListener(new androidx.core.widget.NestedScrollView.OnScrollChangeListener() {
            @Override
            public void onScrollChange(@NonNull androidx.core.widget.NestedScrollView v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {

                if (scrollY > oldScrollY) {


                    if (scrollY >= (v.getChildAt(0).getMeasuredHeight() - v.getMeasuredHeight())) {

                        if (!isLoading && !isLastPage) {

                            viewModel.fetchNextPage();
                        }
                    }
                }
            }
        });












        viewModel.triggerFetchMR();







        tabLayoutAdminOrder.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                int position = tab.getPosition();

                if (position == 0) {
                    layoutOrderHistoryContainer.setVisibility(View.VISIBLE);
                    layoutAchievementContainer.setVisibility(View.GONE);
                    Toast.makeText(getContext(), "Order History Loaded", Toast.LENGTH_SHORT).show();
                } else if (position == 1) {
                    layoutOrderHistoryContainer.setVisibility(View.GONE);
                    layoutAchievementContainer.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Achievement Board Loaded", Toast.LENGTH_SHORT).show();

                }


            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        });













        viewModel.loadMPOAchievement(selectedUserId);
        viewModel.getAchievementTargetLive().observe(getViewLifecycleOwner(),aLong -> {

            if (aLong != null) {
                tvTargetAmount.setText(String.format(Locale.US, "৳ %,d", aLong));

                if ("ALL_MR".equalsIgnoreCase(selectedUserId)) {
                    tvTargetTitle.setText("Company Target");
                } else {
                    tvTargetTitle.setText("1 Year Target");
                }
            }

        });



        viewModel.getAchievementSalesLive().observe(getViewLifecycleOwner(), sales -> {
            if (sales != null) {
                tvAchievedTotalSales.setText(String.format(Locale.US, "৳ %.2f", sales));
            }
        });





        viewModel.getAchievementPercentageLive().observe(getViewLifecycleOwner(),integer -> {



            tvAchievementPercentage.setText(integer + "%");


            yearlyCircularProgress.setProgress(Math.min(integer, 100));


            int progressColor;

            if (integer < 50) {
                progressColor = android.graphics.Color.parseColor("#EF4444");
            } else if (integer < 70) {
                progressColor = android.graphics.Color.parseColor("#FFAE6E");
            } else if (integer < 80){
                progressColor = android.graphics.Color.parseColor("#C1EBE9");
            }
            else {
                progressColor = android.graphics.Color.parseColor("#1493A5");
            }


            android.graphics.drawable.LayerDrawable layerDrawable =
                    (android.graphics.drawable.LayerDrawable) yearlyCircularProgress.getProgressDrawable();

            if (layerDrawable != null) {

                android.graphics.drawable.Drawable progressDrawable =
                        layerDrawable.findDrawableByLayerId(android.R.id.progress);

                if (progressDrawable != null) {
                    progressDrawable.setColorFilter(progressColor, android.graphics.PorterDuff.Mode.SRC_IN);
                }
            }




        });


















        return view;
    }






    private void triggerFreshDataLoad(){
        if (managerOrderFlowAdapter != null) {
            managerOrderFlowAdapter.clearList();
        }
        viewModel.resetFetchOrders(selectedUserId, selectedDate);
    }




    private void updateTopAnalytics() {

    }


    private void openMaterialDatePicker() {
        MaterialDatePicker<Long> materialDatePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Order Date")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();

        materialDatePicker.addOnPositiveButtonClickListener(selection -> {
            Date selectedSubDate = new Date(selection);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            selectedDate = dateFormat.format(selectedSubDate);
            tvAdminOrderSelectedDate.setText(selectedDate);

            triggerFreshDataLoad();
        });

        materialDatePicker.show(getChildFragmentManager(), "ADMIN_ORDER_DATE_PICKER");
    }










}