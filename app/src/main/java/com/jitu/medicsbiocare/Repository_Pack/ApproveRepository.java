package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;

import java.util.ArrayList;
import java.util.List;

public class ApproveRepository {


    private DatabaseReference reference;

    public ApproveRepository() {
        this.reference = FirebaseDatabase.getInstance().getReference("TourPlans");
    }








    public MutableLiveData<List<TourPlanModel>> getPendingTour(){

        MutableLiveData<List<TourPlanModel>> pendingPlansData = new MutableLiveData<>();

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

              List<TourPlanModel>  temList = new ArrayList<>();

              if (snapshot.exists()){

                  for (DataSnapshot uidSnapshot : snapshot.getChildren()){
                      String userId = uidSnapshot.getKey();


                      for (DataSnapshot dateSnapshot : uidSnapshot.getChildren()){
                          String date = dateSnapshot.getKey();

                          for (DataSnapshot modelSnapshot : dateSnapshot.getChildren()){
                              TourPlanModel model = modelSnapshot.getValue(TourPlanModel.class);


                              if (model != null && "PENDING".equalsIgnoreCase(model.getStatus())){

                                  model.setPlanKey(modelSnapshot.getKey());
                                  model.setUserId(userId);
                                  model.setTour_date(date);
                                  temList.add(model);

                              }


                          }

                      }

                  }

              }

           pendingPlansData.setValue(temList);



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        return pendingPlansData;

    }








}
