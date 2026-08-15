package com.jitu.medicsbiocare.Fragment_Pack;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.jitu.medicsbiocare.Adapter_Pack.ProductAdapter;
import com.jitu.medicsbiocare.CommonActivity_Pack.HmPrdctViAlActivity;
import com.jitu.medicsbiocare.CommonActivity_Pack.SearchActivity;
import com.jitu.medicsbiocare.R;
import com.jitu.medicsbiocare.ViewModel_Pack.ProductView;


public class HomeFrag extends Fragment {

    private RecyclerView rvProducts;
    private ProductAdapter productAdapter;
    private ProductView productView;
    private ImageView btnSearch;
    private TextView home_ViewAll;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_home, container, false);



        // go to search activity
        btnSearch = view.findViewById(R.id.btnSearch);
        btnSearch.setFocusable(false);
        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireActivity(), SearchActivity.class));
            }
        });










        rvProducts = view.findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        productAdapter = new ProductAdapter();
        rvProducts.setAdapter(productAdapter);



        productView = new ViewModelProvider(this).get(ProductView.class);


        productView.getProducts().observe(getViewLifecycleOwner(), list -> {

            if (list != null && !list.isEmpty()) {
                productAdapter.submitList(list);
            } else {
                Toast.makeText(getContext(), "Failed to load products or Database is empty!", Toast.LENGTH_SHORT).show();
            }

        });




        // go to view all
        home_ViewAll = view.findViewById(R.id.home_ViewAll);
        home_ViewAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(requireActivity(), HmPrdctViAlActivity.class));
            }
        });





        return view;
    }
}