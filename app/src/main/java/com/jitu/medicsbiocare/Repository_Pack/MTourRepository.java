package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import android.util.Log;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;

import java.util.ArrayList;
import java.util.List;

public class MTourRepository {

    private final DatabaseReference reference;

    public MTourRepository() {
        this.reference = FirebaseDatabase.getInstance().getReference("TourPlans");
    }

    public MutableLiveData<List<TourPlanModel>> getMTourPlans(String dateKey) {
        MutableLiveData<List<TourPlanModel>> tourPlansData = new MutableLiveData<>();

        if (dateKey == null || dateKey.isEmpty()) {
            tourPlansData.setValue(new ArrayList<>());
            return tourPlansData;
        }

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TourPlanModel> planList = new ArrayList<>();

                if (snapshot.exists()) {

                    for (DataSnapshot userSnapshot : snapshot.getChildren()) {


                        DataSnapshot dateSnapshot = userSnapshot.child(dateKey);

                        if (dateSnapshot.exists()) {

                            for (DataSnapshot dataSnapshot : dateSnapshot.getChildren()) {
                                
                                TourPlanModel model = dataSnapshot.getValue(TourPlanModel.class);

                                if (model != null) {
                                    planList.add(model);
                                }
                            }
                        }
                        
                        
                    }
                }

                Log.d("DEBUG_TAG", "Manager Total Plans Found: " + planList.size() + " for date: " + dateKey);
                tourPlansData.setValue(planList);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("DEBUG_TAG", "Firebase Error: " + error.getMessage());
                tourPlansData.setValue(null);
            }
        });

        return tourPlansData;
    }


}