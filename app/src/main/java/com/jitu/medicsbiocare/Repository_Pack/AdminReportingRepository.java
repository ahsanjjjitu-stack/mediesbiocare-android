package com.jitu.medicsbiocare.Repository_Pack;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.UserModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminReportingRepository {


    private final DatabaseReference mrRef;
    private final DatabaseReference orderRef;
    private final int PAGE_SIZE = 10;




    public AdminReportingRepository(){
        mrRef = FirebaseDatabase.getInstance().getReference("User");
        orderRef = FirebaseDatabase.getInstance().getReference("Orders");
    }


    public MutableLiveData<List<UserModel>> getMRListData(){

        MutableLiveData<List<UserModel>> data = new MutableLiveData<>();

        Query query = mrRef.orderByChild("role").equalTo("mr");


        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                List<UserModel> tempList = new ArrayList<>();

                UserModel allMRPlaceholder = new UserModel();
                allMRPlaceholder.setUserId("ALL_MR");
                allMRPlaceholder.setUserName("All MPO");
                tempList.add(allMRPlaceholder);

                if (snapshot.exists()){

                    for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                        UserModel model = dataSnapshot.getValue(UserModel.class);

                        if (model != null){
                            tempList.add(model);
                        }

                    }

                }

                data.setValue(tempList);



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        return data;


    }









    public MutableLiveData<List<DoctorVisitModel>> getDoctorVisitList(String mrId, String selectedDate){

        MutableLiveData<List<DoctorVisitModel>> data = new MutableLiveData<>();


        if (mrId == null || mrId.isEmpty() || selectedDate == null || selectedDate.isEmpty()) {
            data.setValue(new ArrayList<>());
            return data;
        }



        if ("ALL_MR".equals(mrId)){



            FirebaseDatabase.getInstance().getReference("DoctorVisits")
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {

                            List<DoctorVisitModel> models = new ArrayList<>();

                            for (DataSnapshot mrSnap : snapshot.getChildren()){

                                if (mrSnap.hasChild(selectedDate)){

                                    DataSnapshot dateSnap = mrSnap.child(selectedDate);

                                    for (DataSnapshot dataSnapshot : dateSnap.getChildren()){
                                        DoctorVisitModel doctorVisitModel = dataSnapshot.getValue(DoctorVisitModel.class);

                                        if (doctorVisitModel != null){
                                            models.add(doctorVisitModel);
                                        }

                                    }


                                }
                            }

                            data.setValue(models);


                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });




        }

        else {


            FirebaseDatabase.getInstance().getReference("DoctorVisits").child(mrId).child(selectedDate)
                    .addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {

                            List<DoctorVisitModel> models = new ArrayList<>();


                            if (snapshot.exists()){
                                for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                                    DoctorVisitModel doctorVisitModel = dataSnapshot.getValue(DoctorVisitModel.class);

                                    if (doctorVisitModel != null){
                                        models.add(doctorVisitModel);
                                    }
                                }
                            }

                            data.setValue(models);

                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {

                        }
                    });





        }

















        return data;


    }











    // order history repository
    public void fetchOrderHistory(String userId, String selectedDate, String lastOrderId, final OnPagedOrdersLoadedListener listener){


        if (selectedDate == null || selectedDate.isEmpty()) {
            listener.onSuccess(new ArrayList<>(), true);
            return;
        }



        if (!"ALL_MR".equalsIgnoreCase(userId)){

            Query query = orderRef.child(userId).child(selectedDate).orderByKey().limitToFirst(PAGE_SIZE);


            if (lastOrderId != null && !lastOrderId.isEmpty()) {
                query = query.startAfter(lastOrderId);
            }



            query.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    List<OrderHistoryModel> orders = new ArrayList<>();

                    if (snapshot.exists()) {
                        for (DataSnapshot orderSnap : snapshot.getChildren()) {
                            OrderHistoryModel model = orderSnap.getValue(OrderHistoryModel.class);
                            if (model != null) orders.add(model);
                        }
                    }


                    boolean isLoadPage = orders.size() < PAGE_SIZE;
                    listener.onSuccess(orders,isLoadPage);


                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });



        }



        else {

            orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    List<OrderHistoryModel> allOrders = new ArrayList<>();

                    for (DataSnapshot userSnap : snapshot.getChildren()){

                        if (userSnap.hasChild(selectedDate)){

                            for (DataSnapshot orderSnap : userSnap.child(selectedDate).getChildren()){
                                OrderHistoryModel model = orderSnap.getValue(OrderHistoryModel.class);
                                if (model != null) allOrders.add(model);
                            }

                        }

                    }


                    int startIndex = 0;
                    if (lastOrderId != null && !lastOrderId.isEmpty()){
                        for (int i = 0; i < allOrders.size(); i++){
                            if (allOrders.get(i).getOrderId().equals(lastOrderId)){
                                startIndex = i + 1;
                                break;
                            }
                        }
                    }



                    int endIndex = Math.min(startIndex + PAGE_SIZE,allOrders.size());
                    List<OrderHistoryModel> pagedList = new ArrayList<>();
                    if (startIndex < allOrders.size()){
                        pagedList = allOrders.subList(startIndex,endIndex);
                    }


                    boolean isLastPage = endIndex >= allOrders.size();
                    listener.onSuccess(pagedList, isLastPage);




                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });






        }





    }







    public interface OnPagedOrdersLoadedListener {
        void onSuccess(List<OrderHistoryModel> orders, boolean isLastPage);
        void onError(String error);
    }










    // fetch all mpo tody totals orders received.
    public void fetchGlobalTodayAnalytics(final OnGlobalAnalyticsLoadedListener listener){


        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String todayDate = sdf.format(new Date());

        orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                double globalTotalSales = 0;
                int globalPendingMemos = 0;

                if (snapshot.exists()){

                    for (DataSnapshot userSnap : snapshot.getChildren()){

                        if (userSnap.hasChild(todayDate)){

                            for (DataSnapshot orderSnap : userSnap.child(todayDate).getChildren()){
                                OrderHistoryModel model = orderSnap.getValue(OrderHistoryModel.class);

                                if (model != null){
                                    globalTotalSales += model.getTotalAmount();

                                    if ("PENDING".equalsIgnoreCase(model.getStatus())) {
                                        globalPendingMemos++;

                                    }
                                }

                            }

                        }

                    }

                }


                listener.onSuccess(globalTotalSales, globalPendingMemos);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });


    }









    // count active MPO
    public void fetchTotalMRCount(final OnCountLoadedListener listener) {
        Query query = mrRef.orderByChild("role").equalTo("mr");

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                int totalMR = 0;
                if (snapshot.exists()) {
                    totalMR = (int) snapshot.getChildrenCount();
                }
                listener.onSuccess(totalMR);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                listener.onError(error.getMessage());
            }
        });
    }


















    public void fetchTargetAmount(String userId,final OnTargetLoadedListener listener){



        if ("ALL_MR".equalsIgnoreCase(userId)){
            FirebaseDatabase.getInstance().getReference("CompanyTarget")
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {

                            long target = 0;

                            if (snapshot.exists() && snapshot.hasChild("target")){
                                Long t = snapshot.child("target").getValue(Long.class);
                                if (t != null) target = t;
                            }
                            listener.onSuccess(target);


                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            listener.onError(error.getMessage());
                        }
                    });
        }

        else {

            mrRef.child(userId).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    long mpoTarget = 0;

                    if (snapshot.exists() && snapshot.hasChild("target")) {
                        Long t = snapshot.child("target").getValue(Long.class);
                        if (t != null) mpoTarget = t;
                    }
                    listener.onSuccess(mpoTarget);

                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    listener.onError(error.getMessage());
                }
            });

        }






    }














    public void fetchAllTimeSales(String userId, final OnSalesLoadedListener listener){



            orderRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {

                    double totalSales = 0;

                    if (snapshot.exists()){

                        if (!"ALL_MR".equalsIgnoreCase(userId)){

                            if (snapshot.hasChild(userId)) {
                                for (DataSnapshot dateSnap : snapshot.child(userId).getChildren()) {
                                    for (DataSnapshot orderSnap : dateSnap.getChildren()) {
                                        OrderHistoryModel model = orderSnap.getValue(OrderHistoryModel.class);
                                        if (model != null) {
                                            totalSales += model.getTotalAmount();
                                        }
                                    }
                                }
                            }

                        }

                        else {
                            for (DataSnapshot userSnap : snapshot.getChildren()){
                                for (DataSnapshot dateSnap : userSnap.getChildren()){
                                    for (DataSnapshot orderSnap : dateSnap.getChildren()){
                                        OrderHistoryModel model = orderSnap.getValue(OrderHistoryModel.class);

                                        if (model != null){
                                            totalSales += model.getTotalAmount();
                                        }

                                    }
                                }
                            }
                        }


                    }
                    listener.onSuccess(totalSales);

                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                }
            });



    }

















    public interface OnGlobalAnalyticsLoadedListener {
        void onSuccess(double totalSales, int pendingMemos);
        void onError(String error);
    }



    public interface OnCountLoadedListener {
        void onSuccess(int count);
        void onError(String error);
    }




    public interface OnTargetLoadedListener {
        void onSuccess(long targetAmount);
        void onError(String error);
    }



    public interface OnSalesLoadedListener {
        void onSuccess(double totalSales);
        void onError(String error);
    }




}
