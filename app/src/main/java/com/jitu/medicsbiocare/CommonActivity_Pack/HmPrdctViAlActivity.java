package com.jitu.medicsbiocare.CommonActivity_Pack;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Adapter_Pack.ProductAdapter;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.ProductView;

public class HmPrdctViAlActivity extends AppCompatActivity {

    private RecyclerView rvProduct_all_recycler;
    private ProductAdapter productAdapter;
    private ProductView productView;
    private ImageView btnSearchBack;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hm_prdct_vi_al);




        btnSearchBack = findViewById(R.id.btnSearchBack);
        btnSearchBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });




        rvProduct_all_recycler = findViewById(R.id.rvProduct_all_recycler);
        rvProduct_all_recycler.setLayoutManager(new GridLayoutManager(this, 2, GridLayoutManager.VERTICAL, false));

        productAdapter = new ProductAdapter();
        rvProduct_all_recycler.setAdapter(productAdapter);



        productView = new ViewModelProvider(this).get(ProductView.class);


        productView.getProducts().observe(this, list -> {

            if (list != null && !list.isEmpty()) {
                productAdapter.submitList(list);
            } else {
                Toast.makeText(this, "Failed to load products or Database is empty!", Toast.LENGTH_SHORT).show();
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



}