package com.jitu.medicsbiocare;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Fragment_Pack.HomeFrag;
import com.jitu.medicsbiocare.Fragment_Pack.MApproveFrag;
import com.jitu.medicsbiocare.Fragment_Pack.ManagerRSM_OrderFlowFra;
import com.jitu.medicsbiocare.Fragment_Pack.ManagerRSM_ReportingFra;
import com.jitu.medicsbiocare.Fragment_Pack.OrderFlowFrag;
import com.jitu.medicsbiocare.Fragment_Pack.ProfileFrag;
import com.jitu.medicsbiocare.Fragment_Pack.ReportingFrag;
import com.jitu.medicsbiocare.Fragment_Pack.TourPlanFrag;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.OtherActivity.LoginAccountActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private BottomNavigationView bottom_navigation_view;
    String role;

    private List<OrderHistoryModel> allOrdersList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        loadRole();
        loadOrdersData();

        bottom_navigation_view = findViewById(R.id.bottom_navigation_view);

        loadFragment(new HomeFrag());

        bottom_navigation_view.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {

                if (menuItem.getItemId() == R.id.home_nav){
                    loadFragment(new HomeFrag());
                    Toast.makeText(MainActivity.this, "Home Loaded", Toast.LENGTH_SHORT).show();
                }

                else if (menuItem.getItemId() == R.id.tour_plan_nav){
                    if ("manager".equals(role) || "rsm".equals(role)){
                        loadFragment(new MApproveFrag());
                        Toast.makeText(MainActivity.this, "Tour Plan Loaded", Toast.LENGTH_SHORT).show();
                    }
                    else if ("mr".equals(role)){
                        loadFragment(new TourPlanFrag());
                        Toast.makeText(MainActivity.this, "Tour Plan Loaded", Toast.LENGTH_SHORT).show();
                    }
                }

                else if (menuItem.getItemId() == R.id.reporting_nav){

                    if ("manager".equals(role) || "rsm".equals(role)){
                        loadFragment(new ManagerRSM_ReportingFra());
                        Toast.makeText(MainActivity.this, "Reporting Loaded", Toast.LENGTH_SHORT).show();
                    }
                    else if ("mr".equals(role)){
                        loadFragment(new ReportingFrag());
                        Toast.makeText(MainActivity.this, "Reporting Loaded", Toast.LENGTH_SHORT).show();
                    }

                }

                else if (menuItem.getItemId() == R.id.orderFlow_nav){

                    if ("manager".equals(role) || "rsm".equals(role)){
                        loadFragment(new ManagerRSM_OrderFlowFra());
                        Toast.makeText(MainActivity.this, "Order Flow Loaded", Toast.LENGTH_SHORT).show();
                    }
                    else if ("mr".equals(role)){
                        loadFragment(new OrderFlowFrag());
                        Toast.makeText(MainActivity.this, "Order Flow Loaded", Toast.LENGTH_SHORT).show();
                    }
                }

                else if (menuItem.getItemId() == R.id.user_nav){
                    loadFragment(new ProfileFrag());
                    Toast.makeText(MainActivity.this, "Profile Loaded", Toast.LENGTH_SHORT).show();
                }

                return true;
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

        insets.setAppearanceLightStatusBars(false);
        insets.setAppearanceLightNavigationBars(true);
    }

    private void loadFragment(Fragment fragment){
        getSupportFragmentManager().beginTransaction().replace(R.id.main, fragment).commit();
    }

    private void loadRole(){
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        FirebaseDatabase.getInstance().getReference("User")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()){
                            role = snapshot.child("role").getValue(String.class);
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }







    private void loadOrdersData() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;

        String currentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();


        FirebaseDatabase.getInstance().getReference("Orders").child(currentUid)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        allOrdersList.clear();
                        if (snapshot.exists()) {
                               /*
                            for (DataSnapshot orderSnapshot : snapshot.getChildren()) {
                                OrderHistoryModel model = orderSnapshot.getValue(OrderHistoryModel.class);
                                if (model != null) {
                                    allOrdersList.add(model);
                                }
                            }
                              */


                            for (DataSnapshot dateSnapshot : snapshot.getChildren()) {
                                for (DataSnapshot orderSnapshot : dateSnapshot.getChildren()) {
                                    OrderHistoryModel model = orderSnapshot.getValue(OrderHistoryModel.class);
                                    if (model != null) {
                                        allOrdersList.add(model);
                                    }
                                }
                            }

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {}
                });
    }
}