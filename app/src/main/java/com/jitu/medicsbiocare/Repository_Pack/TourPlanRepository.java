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

public class TourPlanRepository {

    private final DatabaseReference rootRef;

    public TourPlanRepository() {
        rootRef = FirebaseDatabase.getInstance().getReference("TourPlans");
    }

    public MutableLiveData<List<TourPlanModel>> getTourPlansByDate(String userId, String selectedDate) {
        MutableLiveData<List<TourPlanModel>> tourPlansData = new MutableLiveData<>();

        if (userId == null || userId.isEmpty() || selectedDate == null || selectedDate.isEmpty()) {
            tourPlansData.setValue(new ArrayList<>());
            return tourPlansData;
        }


        DatabaseReference dateRef = rootRef.child(userId).child(selectedDate);

        Log.d("DEBUG_TAG", "Fetching from Path: TourPlans/" + userId + "/" + selectedDate);

        dateRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<TourPlanModel> planList = new ArrayList<>();

                Log.d("DEBUG_TAG", "Total plans found for this date: " + snapshot.getChildrenCount());

                for (DataSnapshot data : snapshot.getChildren()) {
                    TourPlanModel model = data.getValue(TourPlanModel.class);
                    if (model != null) {
                        planList.add(model);
                        Log.d("DEBUG_TAG", "Loaded Doctor: " + model.getDoctorName());
                    }
                }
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