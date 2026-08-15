package com.jitu.medicsbiocare.OtherActivity;

import android.app.ProgressDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Adapter_Pack.OrderItemsAdapter;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.OrderItem;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.TimeZone;

public class NewOrderActivity extends AppCompatActivity {


    // Top Header & Widgets
    private ImageView btnBack, btnSearch, btnNotification;
    private LinearLayout layoutDatePicker;
    private TextView tvSelectedDate,tvDiscountAmount;

    // Step 2: Client Inputs
    private EditText etClientName, etArea;
    private Spinner spinnerClientType;

    // Step 3: Product Inputs
    private Spinner spinnerProduct;
    private EditText etQuantity, etUnitPrice;
    private androidx.appcompat.widget.AppCompatButton btnAddItem;

    // Step 4: Preview & Bottom Bar
    private androidx.recyclerview.widget.RecyclerView rvSelectedItems;
    private TextView tvGrandTotal;
    private androidx.appcompat.widget.AppCompatButton btnSubmit;







    private long selectedDateTimestamp = System.currentTimeMillis();
    private double subTotalAmount = 0.0;
    private double finalGrandTotal = 0.0;
    private double finalDiscountAmount = 0.0;
    private double discountPercentage = 0.0;
    private ArrayList<OrderItem> orderItemList;
    private OrderItemsAdapter orderItemsAdapter;




    private OrderHistoryModel editModel;
    private String originalDateKey;





    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_order);

        editModel = (OrderHistoryModel) getIntent().getSerializableExtra("orderHistory");





        // 1. Top Action Bar / Header IDs
        btnBack = findViewById(R.id.btnBack);
        btnSearch = findViewById(R.id.btnSearch);
        btnNotification = findViewById(R.id.btnNotification);

        // 2. Step 1: Schedule IDs
        layoutDatePicker = findViewById(R.id.layoutDatePicker);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);

        // 3. Step 2: Client Details IDs
        etClientName = findViewById(R.id.etClientName);
        spinnerClientType = findViewById(R.id.spinnerClientType);
        etArea = findViewById(R.id.etArea);

        // 4. Step 3: Add Medicine Items IDs
        spinnerProduct = findViewById(R.id.spinnerProduct);
        etQuantity = findViewById(R.id.etQuantity);
        etUnitPrice = findViewById(R.id.etUnitPrice);
        btnAddItem = findViewById(R.id.btnAddItem);

        // 5. Step 4 & Bottom Footer IDs
        rvSelectedItems = findViewById(R.id.rvSelectedItems);
        tvGrandTotal = findViewById(R.id.tvGrandTotal);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvDiscountAmount = findViewById(R.id.tvDiscountAmount);






        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });








        // open calender

        setUpTodayDate();

        layoutDatePicker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDatePicker();
            }
        });







        // client type
        String[] clientType = {"Chemist", "Doctor","Institution"};
        ArrayAdapter<String> clientTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,clientType);
        spinnerClientType.setAdapter(clientTypeAdapter);






        String[] medicine = {"Mehurica", "Tylo-D3", "Medi Joint"};
        ArrayAdapter<String> medicineAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, medicine);
        spinnerProduct.setAdapter(medicineAdapter);

        spinnerProduct.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedProduct = parent.getItemAtPosition(position).toString();

                if (selectedProduct.equals("Mehurica")) {
                    etUnitPrice.setText("871");
                } else if (selectedProduct.equals("Tylo-D3")) {
                    etUnitPrice.setText("616");
                } else if (selectedProduct.equals("Medi Joint")) {
                    etUnitPrice.setText("1188");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                etUnitPrice.setText("");
            }
        });























        // item add code
        btnAddItem.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAndAddItem();
            }
        });












        // setup recycler view
        rvSelectedItems.setLayoutManager(new LinearLayoutManager(this));
        orderItemList = new ArrayList<>();
        orderItemsAdapter = new OrderItemsAdapter(orderItemList, (index, itemPrice) -> {

            if (index >= 0 && index < orderItemList.size()) {
                orderItemList.remove(index);

                orderItemsAdapter.notifyItemRemoved(index);
                orderItemsAdapter.notifyItemRangeChanged(index, orderItemList.size());

                subTotalAmount -= itemPrice;
                updateLiveCalculation();
            }
        });


        rvSelectedItems.setAdapter(orderItemsAdapter);














        if (editModel != null){

            etClientName.setText(editModel.getClientName());
            etArea.setText(editModel.getArea());
            tvSelectedDate.setText(editModel.getOrderDate());


            String[] clientTypeOptions = {"Chemist", "Doctor", "Institution"};
            for (int i = 0; i < clientTypeOptions.length; i++) {
                if (clientTypeOptions[i].equalsIgnoreCase(editModel.getClientType())) {
                    spinnerClientType.setSelection(i);
                    break;
                }
            }




            if (editModel.getOrderItem() != null) {
                orderItemList.addAll(editModel.getOrderItem());
                for (OrderItem item : editModel.getOrderItem()) {
                    subTotalAmount += (item.getQuantity() * item.getPrice());
                }
                updateLiveCalculation();
            }

            btnSubmit.setText("Update Order");








        }




















        // save firebase all data
        btnSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                saveAllData();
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

        insets.setAppearanceLightStatusBars(true);
        insets.setAppearanceLightNavigationBars(true);
    }












    



    // select date method
    private void setUpTodayDate(){
        Calendar currentCalender = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String formatDate = dateFormat.format(currentCalender.getTime());
        tvSelectedDate.setText(formatDate);
        selectedDateTimestamp = currentCalender.getTimeInMillis();
    }















    private void openDatePicker(){

        MaterialDatePicker.Builder<Long> builder = MaterialDatePicker.Builder.datePicker();
        builder.setTitleText("Select Tour Date");
        builder.setSelection(selectedDateTimestamp);


        //  builder.setTheme(R.style.CustomTimePickerTheme);


        final MaterialDatePicker<Long> materialDatePicker = builder.build();


        materialDatePicker.addOnPositiveButtonClickListener( selection ->{

            selectedDateTimestamp = selection;

            Calendar utcCalender = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            utcCalender.setTimeInMillis(selection);

            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            String selectedTimeStar = dateFormat.format(utcCalender.getTime());

            tvSelectedDate.setText(selectedTimeStar);

        });

        materialDatePicker.show(getSupportFragmentManager(),"MATERIAL_DATE_PICKER");

    }






















    // order add method
    private void calculateAndAddItem(){

        String qtyStr = etQuantity.getText().toString().trim();
        String priceStr = etUnitPrice.getText().toString().trim();
        String productName = spinnerProduct.getSelectedItem().toString();

        if (TextUtils.isEmpty(qtyStr) || TextUtils.isEmpty(priceStr)) {
            Toast.makeText(this, "Please enter Quantity and Unit Price", Toast.LENGTH_SHORT).show();
            return;
        }



        int quantity = Integer.parseInt(qtyStr);
        double unitPrice = Double.parseDouble(priceStr);
        double itemTotalPrice = quantity * unitPrice;


        subTotalAmount += itemTotalPrice;
        OrderItem model = new OrderItem(productName,quantity,unitPrice);
        orderItemList.add(model);


        orderItemsAdapter.notifyDataSetChanged();

        updateLiveCalculation();

        etQuantity.setText("");
        etUnitPrice.setText("");
        Toast.makeText(this, productName + " added successfully!", Toast.LENGTH_SHORT).show();


    }








    private void updateLiveCalculation(){

        if (subTotalAmount >= 1000 && subTotalAmount <= 1999) {
            discountPercentage = 1;
            finalDiscountAmount = (subTotalAmount * discountPercentage) / 100;
        } else if (subTotalAmount >= 2000 && subTotalAmount <= 4999) {
            discountPercentage = 2;
            finalDiscountAmount = (subTotalAmount * discountPercentage) / 100;
        } else if (subTotalAmount >= 5000) {
            discountPercentage = 3;
            finalDiscountAmount = 150.0;
        } else {
            discountPercentage = 0;
            finalDiscountAmount = 0.0;
        }

        finalGrandTotal = subTotalAmount - finalDiscountAmount;


        tvDiscountAmount.setText(String.format(Locale.US, "-৳ %.2f", finalDiscountAmount));
        tvGrandTotal.setText(String.format(Locale.US, "৳ %.2f", finalGrandTotal));


    }
















    private void saveAllData(){


        String clientName = etClientName.getText().toString().trim();
        String clientType = spinnerClientType.getSelectedItem().toString();
        String area = etArea.getText().toString().trim();
        String orderDateKey = orderDateKey = tvSelectedDate.getText().toString().trim();



        if (TextUtils.isEmpty(clientName)) {
            etClientName.setError("Pharmacy name required");
            return;
        }
        if (TextUtils.isEmpty(area)) {
            etArea.setError("Area description required");
            return;
        }
        if (orderItemList == null || orderItemList.isEmpty()) {
            Toast.makeText(this, "Please add at least one product item!", Toast.LENGTH_SHORT).show();
            return;
        }



        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setTitle("Please Wait...");
        dialog.setMessage("Order Submit...");
        dialog.setCancelable(false);
        dialog.show();





        DatabaseReference orderRef = FirebaseDatabase.getInstance().getReference("Orders")
                .child(FirebaseAuth.getInstance().getCurrentUser().getUid()).child(orderDateKey);

        String pushKey;
        if (editModel != null){
            pushKey = editModel.getOrderId();
        }
        else {
            pushKey = orderRef.push().getKey();
        }


       ArrayList<HashMap<String,Object>> orderList = new ArrayList<>();


        for (OrderItem orderItem : orderItemList) {

            HashMap<String, Object> itemMap = new HashMap<>();
            itemMap.put("productName", orderItem.getProductName());
            itemMap.put("quantity", orderItem.getQuantity());
            itemMap.put("price", orderItem.getPrice());

            orderList.add(itemMap);

        }


        HashMap<String, Object> orderMap = new HashMap<>();

        orderMap.put("userId",FirebaseAuth.getInstance().getCurrentUser().getUid());
        orderMap.put("orderId", pushKey);
        orderMap.put("orderDate",orderDateKey);
        orderMap.put("clientName", clientName);
        orderMap.put("clientType", clientType);
        orderMap.put("area", area);
        orderMap.put("totalAmount", finalGrandTotal);
        orderMap.put("discountAmount",finalDiscountAmount);
        orderMap.put("timestamp", System.currentTimeMillis());
        orderMap.put("status","PENDING");
        orderMap.put("OrderItem", orderList);




        orderRef.child(pushKey).setValue(orderMap).addOnCompleteListener(
                new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()){
                            dialog.dismiss();
                            showSuccessToast(NewOrderActivity.this, "Success");
                            finish();
                        }
                    }
                }
        );


    }







    public void showSuccessToast(AppCompatActivity activity, String message) {
        LayoutInflater inflater = activity.getLayoutInflater();
        View layout = inflater.inflate(R.layout.toast_design, activity.findViewById(R.id.toast_text));

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        Toast toast = new Toast(activity.getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);

        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 150);

        toast.setView(layout);

        toast.show();
    }













}