package com.jitu.medicsbiocare.Fragment_Pack;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Adapter_Pack.OrderHistoryAdapter;
import com.jitu.medicsbiocare.CommonActivity_Pack.SearchActivity;
import com.jitu.medicsbiocare.Model_Pack.HistoryRowItem;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.OrderItem;
import com.jitu.medicsbiocare.OtherActivity.NewOrderActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.OrderHistoryViewModel;

import java.util.ArrayList;


public class OrderFlowFrag extends Fragment {



    private FloatingActionButton fabNewOrder;
    private ImageView btnSearch;
    private TabLayout tabLayout;
    private NestedScrollView nestedScrollView;
    private RecyclerView recyclerView;
    private CardView achievement_card;
    private OrderHistoryViewModel historyViewModel;
    private OrderHistoryAdapter orderHistoryAdapter;
    private TextView tvTodayTotalAmount,tvTotalMemoCount,load_last_dataProgress,tvTargetPercentage
            ,tvCurrentAchievedAmount,target_amount;
    private ProgressBar yearlyCircularProgress;
    private LinearLayoutManager layoutManager;
    private final ArrayList<HistoryRowItem> allItemsList = new ArrayList<>();






    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_order_flow, container, false);



        // tab layout
        historyViewModel = new ViewModelProvider(this).get(OrderHistoryViewModel.class);
        tabLayout = view.findViewById(R.id.tabLayout);
        nestedScrollView = view.findViewById(R.id.nestedScrollView);
        load_last_dataProgress = view.findViewById(R.id.load_last_dataProgress);
        recyclerView = view.findViewById(R.id.recyclerView);
        achievement_card = view.findViewById(R.id.achievement_card);
        tvTodayTotalAmount = view.findViewById(R.id.tvTodayTotalAmount);
        tvTotalMemoCount = view.findViewById(R.id.tvTotalMemoCount);
        layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        target_amount = view.findViewById(R.id.target_amount);
        btnSearch = view.findViewById(R.id.btnSearch);






        btnSearch.setFocusable(false);
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireActivity(), SearchActivity.class));
            }
        });



        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                String tabText = tab.getText().toString();
                int position = tab.getPosition();

                if (position == 0){
                    achievement_card.setVisibility(View.GONE);
                    fabNewOrder.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.VISIBLE);
                    Toast.makeText(getContext(), "Order History Loaded", Toast.LENGTH_SHORT).show();
                }
                else {
                    fabNewOrder.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.GONE);
                    achievement_card.setVisibility(View.VISIBLE);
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











        historyViewModel.startTrackingTodayStats();
        historyViewModel.getTodayTotalAmount().observe(getViewLifecycleOwner(), totalAmount -> {
            if (totalAmount != null) {
                tvTodayTotalAmount.setText(String.format(java.util.Locale.US, "৳ %.2f", totalAmount));
            }
        });


        historyViewModel.getTotalMemos().observe(getViewLifecycleOwner(), activeMemos -> {
            if (activeMemos != null) {
                tvTotalMemoCount.setText(String.valueOf(activeMemos));
            }
        });









        orderHistoryAdapter = new OrderHistoryAdapter(allItemsList,model -> {
            showOrderDetailsBottomSheet(model);
        });
        recyclerView.setAdapter(orderHistoryAdapter);











        fabNewOrder = view.findViewById(R.id.fabNewOrder);
        fabNewOrder.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), NewOrderActivity.class);
            startActivity(intent);
        });













        // achievement code


        yearlyCircularProgress = view.findViewById(R.id.yearlyCircularProgress);
        tvTargetPercentage = view.findViewById(R.id.tvTargetPercentage);
        tvCurrentAchievedAmount = view.findViewById(R.id.tvCurrentAchievedAmount);

        historyViewModel.loadAllTimeTotalSales();
        historyViewModel.getAllTimeTotalSalesLiveData().observe(getViewLifecycleOwner(),aDouble -> {
            if (aDouble != null){
                updateYearlyCircularAchievement(aDouble);
            }
        });











        return view;
    }




    @Override
    public void onResume() {
        super.onResume();
        if (historyViewModel != null) {
            historyViewModel.loadOrders(false);
        }
    }






    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

       // load_last_dataProgress.setVisibility(View.GONE);


        historyViewModel.getHistoryLiveData().observe(getViewLifecycleOwner(), historyRowItems -> {


           /* if (historyViewModel.isMaxDataReached()) {
                load_last_dataProgress.setVisibility(View.GONE);
            } else {
                load_last_dataProgress.setVisibility(View.GONE);
            }

            */



            if (historyRowItems != null && !historyRowItems.isEmpty()) {
                recyclerView.setVisibility(View.VISIBLE);
                allItemsList.clear();
                allItemsList.addAll(historyRowItems);
                orderHistoryAdapter.notifyDataSetChanged();
            } else if (allItemsList.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
            }
        });



        nestedScrollView.setOnScrollChangeListener(
                new NestedScrollView.OnScrollChangeListener() {
                    @Override
                    public void onScrollChange(
                            NestedScrollView v,
                            int scrollX,
                            int scrollY,
                            int oldScrollX,
                            int oldScrollY) {

                        if (scrollY > oldScrollY) {

                            View view = v.getChildAt(v.getChildCount() - 1);

                            int diff = view.getBottom()
                                    - (v.getHeight() + v.getScrollY());

                            if (diff <= 0) {

                                if (historyViewModel.isMaxDataReached()) {
                                  //  load_last_dataProgress.setVisibility(View.GONE);
                                    return;
                                }

                                if (!historyViewModel.isLoading()) {
                                   // load_last_dataProgress.setVisibility(View.VISIBLE);
                                    historyViewModel.loadOrders(true);
                                }
                            }
                        }
                    }
                });




    }























    // open bottom sheet for order details
    public void showOrderDetailsBottomSheet(OrderHistoryModel model){


        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(getContext());

        View view = getLayoutInflater().inflate(R.layout.dialog_order_details, null);
        bottomSheetDialog.setContentView(view);



        TextView tvBsClientName = view.findViewById(R.id.tvBsClientName);
        TextView tvBsClientType = view.findViewById(R.id.tvBsClientType);
        TextView tvBsOrderId = view.findViewById(R.id.tvBsOrderId);
        TextView tvBsArea = view.findViewById(R.id.tvBsArea);
        TextView tvBsTime = view.findViewById(R.id.tvBsTime);
        TextView tvBsDiscount = view.findViewById(R.id.tvBsDiscount);
        TextView tvBsGrandTotal = view.findViewById(R.id.tvBsGrandTotal);
        RecyclerView rvBsProducts = view.findViewById(R.id.rvBsProducts);
        androidx.appcompat.widget.AppCompatButton btnBsClose = view.findViewById(R.id.btnBsClose);



        tvBsClientName.setText(model.getClientName());
        tvBsClientType.setText(model.getClientType());
        tvBsOrderId.setText("#ID: " + (model.getOrderId().length() > 10 ? model.getOrderId().substring(0, 10) + "..." : model.getOrderId()));
        tvBsArea.setText(model.getArea());




        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US);
            tvBsTime.setText(sdf.format(new java.util.Date(model.getTimestamp())));
        } catch (Exception e) {
            tvBsTime.setText("--:--");
        }





        tvBsDiscount.setText(String.format(java.util.Locale.US, "-৳ %.2f", model.getDiscountAmount()));
        tvBsGrandTotal.setText(String.format(java.util.Locale.US, "৳ %.2f", model.getTotalAmount()));





        // product item recycler view
        rvBsProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        RecyclerView.Adapter OrderItemAdapter = new RecyclerView.Adapter() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = getLayoutInflater().inflate(R.layout.item_bs_product_row, parent, false);
                return new RecyclerView.ViewHolder(v) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

                TextView name = holder.itemView.findViewById(R.id.tvBsRowProductName);
                TextView qty = holder.itemView.findViewById(R.id.tvBsRowQty);
                TextView price = holder.itemView.findViewById(R.id.tvBsRowPrice);


                OrderItem item = model.getOrderItem().get(position);

                name.setText(item.getProductName());
                qty.setText(String.valueOf(item.getQuantity()));
                price.setText(String.format(java.util.Locale.US, "৳ %.2f", item.getPrice()));



            }

            @Override
            public int getItemCount() {
                return model.getOrderItem() != null ? model.getOrderItem().size() : 0;
            }
        };


        rvBsProducts.setAdapter(OrderItemAdapter);






        btnBsClose.setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.show();








    }











    private void updateYearlyCircularAchievement(double totalSalesAmount) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists() && snapshot.child("target").getValue() != null) {

                            Double yearlyTarget = 0.0;
                            Object targetValue = snapshot.child("target").getValue();

                            if (targetValue instanceof Long) {
                                yearlyTarget = ((Long) targetValue).doubleValue();
                            } else if (targetValue instanceof Double) {
                                yearlyTarget = (Double) targetValue;
                            }

                            if (yearlyTarget > 0) {
                                updateUIWithData(totalSalesAmount, yearlyTarget);
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }



    private void updateUIWithData(double totalSalesAmount, double yearlyTarget) {

        target_amount.setText(String.format(java.util.Locale.US, "৳ %.2f", yearlyTarget));

        int percentage = (int) ((totalSalesAmount / yearlyTarget) * 100);
        if (percentage > 100) percentage = 100;

        tvTargetPercentage.setText(percentage + "%");
        tvCurrentAchievedAmount.setText(String.format(java.util.Locale.US, "৳ %.2f", totalSalesAmount));

        yearlyCircularProgress.setProgress(percentage);

        int progressColor;
        if (percentage < 50) {
            progressColor = android.graphics.Color.parseColor("#EF4444");
        } else if (percentage < 70) {
            progressColor = android.graphics.Color.parseColor("#FFAE6E");
        } else if (percentage < 80){
            progressColor = android.graphics.Color.parseColor("#C1EBE9");
        } else {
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
    }










}










