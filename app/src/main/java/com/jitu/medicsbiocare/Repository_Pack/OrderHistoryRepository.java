package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.HistoryRowItem;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Locale;

public class OrderHistoryRepository {

    private DatabaseReference reference;
    private FirebaseAuth auth;
    private String lastLoadedDateKey = null;
    private boolean isMaxDataReached = false;



    public OrderHistoryRepository(){
        reference = FirebaseDatabase.getInstance().
                getReference("Orders");
        auth = FirebaseAuth.getInstance();
    }




    public void resetPagination(){
        lastLoadedDateKey = null;
        isMaxDataReached = false;
    }








    public MutableLiveData<ArrayList<HistoryRowItem>> fetchGroupedOrderHistory(boolean isLoadMore){

        MutableLiveData<ArrayList<HistoryRowItem>> mutableLiveData = new MutableLiveData<>();
        String userId = auth.getCurrentUser().getUid();


        if (userId == null || isMaxDataReached){
            mutableLiveData.setValue(new ArrayList<>());
            return mutableLiveData;
        }


        Query query = reference.child(userId).orderByKey().limitToLast(5);


        if (isLoadMore && lastLoadedDateKey != null){
            query = reference.child(userId).orderByKey().endBefore(lastLoadedDateKey).limitToLast(5);
        }






        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {


                ArrayList<HistoryRowItem> masterList = new ArrayList<>();

                if (!snapshot.exists() || snapshot.getChildrenCount() == 0){
                    if (isLoadMore) isMaxDataReached = true;
                    mutableLiveData.setValue(masterList);
                    return;
                }

                ArrayList<DataSnapshot> dateSnapshots = new ArrayList<>();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                    dateSnapshots.add(dataSnapshot);
                }

                Collections.reverse(dateSnapshots);

                lastLoadedDateKey = dateSnapshots.get(dateSnapshots.size() - 1).getKey();

                for (DataSnapshot dateSnapShot : dateSnapshots) {
                    String dateKey = dateSnapShot.getKey();

                    ArrayList<OrderHistoryModel> ordersInThisDate = new ArrayList<>();

                    for (DataSnapshot orderSnapShot : dateSnapShot.getChildren()) {
                        OrderHistoryModel model = orderSnapShot.getValue(OrderHistoryModel.class);
                        if (model != null) {
                            ordersInThisDate.add(model);
                        }
                    }

                    Collections.sort(ordersInThisDate, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));

                    if (!ordersInThisDate.isEmpty()) {
                        masterList.add(new HistoryRowItem(dateKey));

                        for (OrderHistoryModel sortedModel : ordersInThisDate) {
                            masterList.add(new HistoryRowItem(sortedModel));
                        }
                    }
                }

                mutableLiveData.setValue(masterList);



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });





        return mutableLiveData;

    }







    public boolean isMaxDataReached() {
        return isMaxDataReached;
    }








    public DatabaseReference getTodayOrdersRef(){

        String userId = (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;
        if (userId == null) return null;

        SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String todayDateKey = sdf.format(new java.util.Date());

        return reference.child(userId).child(todayDateKey);

    }





    public MutableLiveData<Double> fetchAllTimeTotalSales(){

        MutableLiveData<Double> totalSalesLiveData = new MutableLiveData<>();
        String userId = (auth.getCurrentUser() != null) ? auth.getCurrentUser().getUid() : null;

        if (userId == null) {
            return totalSalesLiveData;
        }


        java.util.Calendar calendar = java.util.Calendar.getInstance();
        int currentYear = calendar.get(java.util.Calendar.YEAR);

        calendar.set(currentYear, java.util.Calendar.JANUARY, 1, 0, 0, 0);
        long startOfYearTimestamp = calendar.getTimeInMillis();

        calendar.set(currentYear, java.util.Calendar.DECEMBER, 31, 23, 59, 59);
        long endOfYearTimestamp = calendar.getTimeInMillis();


        reference.child(userId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                double yearlyTotalSum = 0.0;

                if (snapshot.exists()){

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()){

                        for (DataSnapshot dataSnapshotKey : dataSnapshot.getChildren()){

                            OrderHistoryModel model = dataSnapshotKey.getValue(OrderHistoryModel.class);

                            if (model != null){

                                long orderTimeStamp = model.getTimestamp();

                                if (orderTimeStamp >= startOfYearTimestamp && orderTimeStamp <= endOfYearTimestamp){
                                    yearlyTotalSum += model.getTotalAmount();
                                }

                            }
                        }
                    }

                }

                totalSalesLiveData.setValue(yearlyTotalSum);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        return totalSalesLiveData;


    }











}









