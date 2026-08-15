package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;

import java.util.ArrayList;
import java.util.List;

public class SubmitRepository {

    DatabaseReference rootRef;
    public SubmitRepository(){
        rootRef = FirebaseDatabase.getInstance().getReference("DoctorVisits");
    }


    public MutableLiveData<List<DoctorVisitModel>> getSubmitDoctorData(String userId,String date){

        MutableLiveData<List<DoctorVisitModel>> data = new MutableLiveData<>();


        if (userId == null || userId.isEmpty() || date == null || date.isEmpty()) {
            data.setValue(new ArrayList<>());
            return data;
        }



        DatabaseReference mainRef = rootRef.child(userId).child(date);


        mainRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<DoctorVisitModel> doctorVisitModels = new ArrayList<>();
                if (snapshot.exists()){

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                        DoctorVisitModel model = dataSnapshot.getValue(DoctorVisitModel.class);

                        if (model != null){
                            doctorVisitModels.add(model);
                        }

                    }

                }

                data.setValue(doctorVisitModels);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });



     return data;

    }


}
