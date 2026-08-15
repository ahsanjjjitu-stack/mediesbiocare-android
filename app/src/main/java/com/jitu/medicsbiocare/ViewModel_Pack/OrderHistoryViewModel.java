package com.jitu.medicsbiocare.ViewModel_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.HistoryRowItem;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Repository_Pack.OrderHistoryRepository;

import java.util.ArrayList;

public class OrderHistoryViewModel extends ViewModel {

    private OrderHistoryRepository repository;
    private final MutableLiveData<ArrayList<HistoryRowItem>> finalHistoryList = new MutableLiveData<>(new ArrayList<>());
    private boolean isLoading = false;



    private MutableLiveData<Double> getTodayTotalAmount = new MutableLiveData<>(0.0);
    private MutableLiveData<Integer> getTotalMemos = new MutableLiveData<>(0);


    public LiveData<Double> getTodayTotalAmount(){
        return getTodayTotalAmount;
    }

    public LiveData<Integer> getTotalMemos(){
        return getTotalMemos;
    }





    public OrderHistoryViewModel(){
        repository = new OrderHistoryRepository();
        loadOrders(false);
    }


    public LiveData<ArrayList<HistoryRowItem>> getHistoryLiveData(){
        return finalHistoryList;
    }







    public void loadOrders(boolean isLoadMore){

        if (isLoading) return;;
        isLoading = true;

        repository.fetchGroupedOrderHistory(isLoadMore).observeForever(newItems ->{

            if (newItems != null && !newItems.isEmpty()){
                ArrayList<HistoryRowItem> currentItems = finalHistoryList.getValue();

                if (currentItems == null) currentItems =  new ArrayList<>();

                if (isLoadMore){
                    currentItems.addAll(newItems);
                }
                else {
                    currentItems = newItems;
                }
                finalHistoryList.setValue(currentItems);


            }
            isLoading = false;


        });






    }




    public boolean isLoading() { return isLoading; }


    public boolean isMaxDataReached() {
        return repository.isMaxDataReached();
    }







    public void startTrackingTodayStats(){
        DatabaseReference todayRef = repository.getTodayOrdersRef();

        if (todayRef == null){
            return;
        }



        todayRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                double totalSum = 0.0;
                int memoCount = 0;


                if (snapshot.exists()){
                    memoCount = (int) snapshot.getChildrenCount();

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                        OrderHistoryModel model = dataSnapshot.getValue(OrderHistoryModel.class);

                        if (model != null){
                            totalSum += model.getTotalAmount();
                        }

                    }

                }

                getTodayTotalAmount.setValue(totalSum);
                getTotalMemos.setValue(memoCount);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }







    private MutableLiveData<Double> allTimeTotalSales = new MutableLiveData<>(0.0);

    public LiveData<Double> getAllTimeTotalSalesLiveData(){
        return allTimeTotalSales;
    }




    public void loadAllTimeTotalSales(){
        repository.fetchAllTimeTotalSales().observeForever(aDouble -> {
            if (aDouble != null){
                allTimeTotalSales.setValue(aDouble);
            }
        });
    }









}





