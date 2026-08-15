package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    private DatabaseReference productRef;


    public ProductRepository(){
        productRef = FirebaseDatabase.getInstance().getReference("products").child("featured_products");
    }


    public MutableLiveData<List<Product>> getProducts(){

        MutableLiveData<List<Product>> data = new MutableLiveData<>();

        productRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                List<Product> list = new ArrayList<>();

                if (snapshot.exists()){

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()){

                        Product product = dataSnapshot.getValue(Product.class);

                        if (product != null){
                            list.add(product);
                        }
                    }

                }

                data.setValue(list);



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        return data;

    }





}
