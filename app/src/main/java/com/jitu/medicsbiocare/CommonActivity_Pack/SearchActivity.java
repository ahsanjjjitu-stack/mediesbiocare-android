package com.jitu.medicsbiocare.CommonActivity_Pack;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.core.widget.NestedScrollView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.jitu.medicsbiocare.Adapter_Pack.ProductAdapter;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.ProductView;

public class SearchActivity extends AppCompatActivity {

    private ImageView btnSearchBack;
    private EditText etSearchInput;
    private TextView tvSearchSectionTitle, btnSearchClear;
    private NestedScrollView searchNested;
    private RecyclerView rvSearchResults;
    private LinearLayout layoutSearchEmptyState;


    private ProductView productViewModel;
    private ProductAdapter productAdapter;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);


        btnSearchBack = findViewById(R.id.btnSearchBack);
        btnSearchClear = findViewById(R.id.btnSearchClear);
        etSearchInput = findViewById(R.id.etSearchInput);
        tvSearchSectionTitle = findViewById(R.id.tvSearchSectionTitle);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        layoutSearchEmptyState = findViewById(R.id.layoutSearchEmptyState);
        searchNested = findViewById(R.id.searchNested);
        etSearchInput.requestFocus();


        btnSearchBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });


        etSearchInput.requestFocus();
        etSearchInput.postDelayed(new Runnable() {
            @Override
            public void run() {
                android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager)
                        getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(etSearchInput, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
                }
            }
        }, 200);





        rvSearchResults.setLayoutManager(new GridLayoutManager(this, 2, GridLayoutManager.VERTICAL, false));
        productAdapter = new ProductAdapter();
        rvSearchResults.setAdapter(productAdapter);



        productViewModel = new ViewModelProvider(this).get(ProductView.class);



        productViewModel.getFilteredProducts().observe(this,list ->{
            if (list != null && !list.isEmpty()){
                layoutSearchEmptyState.setVisibility(View.GONE);
                searchNested.setVisibility(View.VISIBLE);
                productAdapter.submitList(list);
            }
            else {
                searchNested.setVisibility(View.GONE);
                layoutSearchEmptyState.setVisibility(View.VISIBLE);
            }
        });













        // search text watcher
        etSearchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void afterTextChanged(Editable s) {

            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

              productViewModel.filterProduct(s.toString());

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