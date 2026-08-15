package com.jitu.medicsbiocare;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Adapter_Pack.TourPlanAdapter;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.ViewModel_Pack.ApproveViewModel;

import java.util.List;

public class ApproveActivity extends AppCompatActivity {

    private ImageView imageView4;
    private RecyclerView rvManagerApproval;
    private TextView tvNoPendingPlans;
    private TourPlanAdapter adapter;
    private ApproveViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_approve);



        imageView4 = findViewById(R.id.imageView4);
        rvManagerApproval = findViewById(R.id.rvManagerApproval);
        tvNoPendingPlans = findViewById(R.id.tvNoPendingPlans);



        imageView4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });



        viewModel = new ViewModelProvider(this).get(ApproveViewModel.class);
        rvManagerApproval.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TourPlanAdapter();
        rvManagerApproval.setAdapter(adapter);




        viewModel.getPendingTour().observe(this,tourPlanModels -> {
            if (tourPlanModels != null && !tourPlanModels.isEmpty()) {
                   adapter.setTourList(tourPlanModels);
            }
            else {
                tvNoPendingPlans.setVisibility(View.VISIBLE);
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


}