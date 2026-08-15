package com.jitu.medicsbiocare.Adapter_Pack;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.OrderItem;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class ManagerOrderFlowAdapter extends RecyclerView.Adapter<ManagerOrderFlowAdapter.ManagerItemViewHolder>{

    private  List<OrderHistoryModel> orderList;
    String role;

    public ManagerOrderFlowAdapter(List<OrderHistoryModel> orderList) {
        this.orderList = orderList;
    }




    @NonNull
    @Override
    public ManagerOrderFlowAdapter.ManagerItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_history_item, parent, false);
        return new ManagerItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ManagerOrderFlowAdapter.ManagerItemViewHolder holder, int position) {

        OrderHistoryModel model = orderList.get(position);





        holder.tvHistoryClientName.setText(model.getClientName());
        holder.tvHistoryArea.setText("area: " + model.getArea());

        if (model.getClientName() != null && !model.getClientName().isEmpty()) {
            String firstLetter = model.getClientName().substring(0, 1).toUpperCase();
            holder.tvAvatarLetter.setText(firstLetter);
        } else {
            holder.tvAvatarLetter.setText("-");
        }

        if (model.getOrderItem() != null) {
            holder.tvHistoryItemCount.setText(model.getOrderItem().size() + " Items");
        } else {
            holder.tvHistoryItemCount.setText("0 Items");
        }

        try {
            long timestamp = model.getTimestamp();
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
            String timeStr = timeFormat.format(new Date(timestamp));
            holder.tvHistoryTime.setText(timeStr);
        } catch (Exception e) {
            holder.tvHistoryTime.setText("--:--");
        }

        holder.tvHistoryTotalAmount.setText(String.format(Locale.US, "৳ %.2f", model.getTotalAmount()));

        if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("PENDING")) {
            holder.tvHistoryStatusBadge.setText("PENDING");
            holder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg);
            holder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
            holder.tvAvatarLetter.setTextColor(Color.parseColor("#FFA000"));

        } else if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED")) {
            holder.tvHistoryStatusBadge.setText("APPROVED");
            holder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg_2);
            holder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0F2F1")));
            holder.tvAvatarLetter.setTextColor(Color.parseColor("#1493A5"));

        } else {
            holder.tvHistoryStatusBadge.setText("CANCELLED");
            holder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg_3);
            holder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
            holder.tvAvatarLetter.setTextColor(Color.parseColor("#C62828"));
        }








        // get role
        FirebaseDatabase.getInstance().getReference("User").child(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()){
                            role = snapshot.child("role").getValue(String.class);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });









        holder.tvHistoryStatusBadge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("manager".equals(role)){
                    if ("PENDING".equalsIgnoreCase(model.getStatus())){
                        openDialog(model,v,position);
                    }
                }
            }
        });














        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                openBottomSheet(model,v,position);
                return true;
            }
        });









        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showOrderDetailsBottomSheet(model,v.getContext());
            }
        });











    }






    private void openDialog(OrderHistoryModel model, View v, int position){


        com.google.android.material.dialog.MaterialAlertDialogBuilder dialogBuilder =
                new com.google.android.material.dialog.MaterialAlertDialogBuilder(v.getContext(),
                        com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog);

        dialogBuilder.setTitle("🔴 Pending Order Action");
        dialogBuilder.setMessage("Are you sure you want to approve or cancel this order for " + model.getClientName() + "?");

        dialogBuilder.setIcon(com.google.android.material.R.drawable.ic_clock_black_24dp);

        dialogBuilder.setPositiveButton("APPROVE", (dialog, which) -> {
            com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Orders")
                    .child(model.getUserId())
                    .child(model.getOrderDate())
                    .child(model.getOrderId())
                    .child("status")
                    .setValue("APPROVED")
                    .addOnSuccessListener(unused -> {
                        android.widget.Toast.makeText(v.getContext(), "Order Approved! 🎯", android.widget.Toast.LENGTH_SHORT).show();
                        model.setStatus("APPROVED");
                        notifyItemChanged(position);
                    });
        });

        dialogBuilder.setNeutralButton("CANCEL ORDER", (dialog, which) -> {
            com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Orders")
                    .child(model.getUserId())
                    .child(model.getOrderDate())
                    .child(model.getOrderId())
                    .child("status")
                    .setValue("CANCELLED")
                    .addOnSuccessListener(unused -> {
                        android.widget.Toast.makeText(v.getContext(), "Order Cancelled! ❌", android.widget.Toast.LENGTH_SHORT).show();
                        model.setStatus("CANCELLED");
                        notifyItemChanged(position);
                    });
        });

        dialogBuilder.setNegativeButton("CLOSE", (dialog, which) -> dialog.dismiss());

        androidx.appcompat.app.AlertDialog alertDialog = dialogBuilder.create();

        if (alertDialog.getWindow() != null) {
            alertDialog.getWindow().getAttributes().windowAnimations = com.google.android.material.R.style.Animation_Material3_BottomSheetDialog;
        }

        alertDialog.show();




    }













    private void openBottomSheet(OrderHistoryModel model, View v, int position){




        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(v.getContext(),
                        com.google.android.material.R.style.ThemeOverlay_Material3_BottomSheetDialog);

        android.view.View sheetView = android.view.LayoutInflater.from(v.getContext())
                .inflate(R.layout.layout_manage_order_bottom_sheet, null);
        bottomSheetDialog.setContentView(sheetView);

        TextView bsClientName = sheetView.findViewById(R.id.bsClientName);
        TextView bsOrderId = sheetView.findViewById(R.id.bsOrderId);

        android.widget.LinearLayout btnBsViewDetails = sheetView.findViewById(R.id.btnBsViewDetails);
        android.widget.LinearLayout btnBsApprove = sheetView.findViewById(R.id.btnBsApprove);
        android.widget.LinearLayout btnBsCancel = sheetView.findViewById(R.id.btnBsCancel);
        android.widget.LinearLayout btnBsShare = sheetView.findViewById(R.id.btnBsShare);

        bsClientName.setText(model.getClientName());
        bsOrderId.setText("Order ID: #" + model.getOrderId());





        btnBsViewDetails.setOnClickListener(v1 -> {
            bottomSheetDialog.dismiss();
            showOrderDetailsBottomSheet(model,v.getContext());
        });



        btnBsApprove.setOnClickListener(v1 -> {

            if ("manager".equals(role)){
                if ("PENDING".equalsIgnoreCase(model.getStatus())){

                    com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Orders")
                            .child(model.getUserId()).child(model.getOrderDate()).child(model.getOrderId()).child("status")
                            .setValue("APPROVED")
                            .addOnSuccessListener(unused -> {
                                android.widget.Toast.makeText(v.getContext(), "Order Approved! 🎯", android.widget.Toast.LENGTH_SHORT).show();
                                model.setStatus("APPROVED");
                                notifyItemChanged(position);
                                bottomSheetDialog.dismiss();
                            });


                }
                else {
                    bottomSheetDialog.dismiss();
                    Toast.makeText(v.getContext(), "Order Already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                }
            }
            else {
                bottomSheetDialog.dismiss();
                Toast.makeText(v.getContext(), "Approve for Manager", Toast.LENGTH_SHORT).show();

            }




        });

        btnBsCancel.setOnClickListener(v1 -> {





            if ("manager".equals(role)){
                if ("PENDING".equalsIgnoreCase(model.getStatus())){


                    com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Orders")
                            .child(model.getUserId()).child(model.getOrderDate()).child(model.getOrderId()).child("status")
                            .setValue("CANCELLED")
                            .addOnSuccessListener(unused -> {
                                android.widget.Toast.makeText(v.getContext(), "Order Cancelled! 🛑", android.widget.Toast.LENGTH_SHORT).show();
                                model.setStatus("CANCELLED");
                                notifyItemChanged(position);
                                bottomSheetDialog.dismiss();
                            });

                }
                else {
                    bottomSheetDialog.dismiss();
                    Toast.makeText(v.getContext(), "Order Already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                }
            }
            else {
                bottomSheetDialog.dismiss();
                Toast.makeText(v.getContext(), "Cancel for Manager", Toast.LENGTH_SHORT).show();
            }





        });





        btnBsShare.setOnClickListener(v1 -> {
            bottomSheetDialog.dismiss();
            android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            String shareBody = "Order Details:\nClient: " + model.getClientName() + "\nAmount: ৳ " + model.getTotalAmount() + "\nStatus: " + model.getStatus();
            shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);
            v.getContext().startActivity(android.content.Intent.createChooser(shareIntent, "Share Order via"));
        });

        bottomSheetDialog.show();






    }















    // open bottom sheet for order details
    public void showOrderDetailsBottomSheet(OrderHistoryModel model, Context context){


        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_order_details, null);
        bottomSheetDialog.setContentView(view);



        TextView tvBsClientName = view.findViewById(R.id.tvBsClientName);
        TextView tvBsClientType = view.findViewById(R.id.tvBsClientType);
        TextView tvBsOrderId = view.findViewById(R.id.tvBsOrderId);
        TextView tvBsArea = view.findViewById(R.id.tvBsArea);
        TextView tvBsTime = view.findViewById(R.id.tvBsTime);
        TextView tvBsDiscount = view.findViewById(R.id.tvBsDiscount);
        TextView tvBsGrandTotal = view.findViewById(R.id.tvBsGrandTotal);
        RecyclerView rvBsProducts = view.findViewById(R.id.rvBsProducts);
        androidx.appcompat.widget.AppCompatButton btnBsClose = view.findViewById(R.id.btnBsClose);



        tvBsClientName.setText(model.getClientName());
        tvBsClientType.setText(model.getClientType());
        tvBsOrderId.setText("#ID: " + (model.getOrderId().length() > 10 ? model.getOrderId().substring(0, 10) + "..." : model.getOrderId()));
        tvBsArea.setText(model.getArea());




        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US);
            tvBsTime.setText(sdf.format(new java.util.Date(model.getTimestamp())));
        } catch (Exception e) {
            tvBsTime.setText("--:--");
        }





        tvBsDiscount.setText(String.format(java.util.Locale.US, "-৳ %.2f", model.getDiscountAmount()));
        tvBsGrandTotal.setText(String.format(java.util.Locale.US, "৳ %.2f", model.getTotalAmount()));





        // product item recycler view
        rvBsProducts.setLayoutManager(new LinearLayoutManager(context));
        RecyclerView.Adapter OrderItemAdapter = new RecyclerView.Adapter() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(context).inflate(R.layout.item_bs_product_row, parent, false);
                return new RecyclerView.ViewHolder(v) {};
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {

                TextView name = holder.itemView.findViewById(R.id.tvBsRowProductName);
                TextView qty = holder.itemView.findViewById(R.id.tvBsRowQty);
                TextView price = holder.itemView.findViewById(R.id.tvBsRowPrice);


                OrderItem item = model.getOrderItem().get(position);

                name.setText(item.getProductName());
                qty.setText(String.valueOf(item.getQuantity()));
                price.setText(String.format(java.util.Locale.US, "৳ %.2f", item.getPrice()));



            }

            @Override
            public int getItemCount() {
                return model.getOrderItem() != null ? model.getOrderItem().size() : 0;
            }
        };


        rvBsProducts.setAdapter(OrderItemAdapter);






        btnBsClose.setOnClickListener(v -> bottomSheetDialog.dismiss());

        bottomSheetDialog.show();








    }




























    @Override
    public int getItemCount() {
        return orderList.size();
    }


    public void addList(List<OrderHistoryModel> newList){
        int startPosition = orderList.size();
        orderList.addAll(newList);
        notifyItemRangeInserted(startPosition, orderList.size());
    }



    public void clearList() {
        orderList.clear();
        notifyDataSetChanged();
    }





    public class ManagerItemViewHolder extends RecyclerView.ViewHolder {


        View viewAvatarBg;
        TextView tvAvatarLetter, tvHistoryClientName, tvHistoryArea, tvHistoryItemCount, tvHistoryTime, tvHistoryTotalAmount, tvHistoryStatusBadge;

        public ManagerItemViewHolder(@NonNull View itemView) {
            super(itemView);

            viewAvatarBg = itemView.findViewById(R.id.viewAvatarBg);
            tvAvatarLetter = itemView.findViewById(R.id.tvAvatarLetter);
            tvHistoryClientName = itemView.findViewById(R.id.tvHistoryClientName);
            tvHistoryArea = itemView.findViewById(R.id.tvHistoryArea);
            tvHistoryItemCount = itemView.findViewById(R.id.tvHistoryItemCount);
            tvHistoryTime = itemView.findViewById(R.id.tvHistoryTime);
            tvHistoryTotalAmount = itemView.findViewById(R.id.tvHistoryTotalAmount);
            tvHistoryStatusBadge = itemView.findViewById(R.id.tvHistoryStatusBadge);


        }
    }
}
