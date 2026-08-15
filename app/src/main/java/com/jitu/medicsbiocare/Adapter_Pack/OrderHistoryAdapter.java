package com.jitu.medicsbiocare.Adapter_Pack;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.HistoryRowItem;
import com.jitu.medicsbiocare.Model_Pack.OrderHistoryModel;
import com.jitu.medicsbiocare.Model_Pack.OrderItem;
import com.jitu.medicsbiocare.OtherActivity.NewOrderActivity;
import com.jitu.medicsbiocare.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class OrderHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder>{

    private final ArrayList<HistoryRowItem> rowItems;
    private final OnOrderClickListener clickListener;
    String role;



    public interface OnOrderClickListener {
        void onOrderClick(OrderHistoryModel model);
    }

    public OrderHistoryAdapter(ArrayList<HistoryRowItem> rowItems, OnOrderClickListener clickListener) {
        this.rowItems = rowItems;
        this.clickListener = clickListener;
    }








    @Override
    public int getItemViewType(int position){
        return rowItems.get(position).getViewType();
    }





    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == HistoryRowItem.TYPE_HEADER) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_date_header, parent, false);
            return new HeaderViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.order_history_item, parent, false);
            return new ItemViewHolder(view);
        }
    }





    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position){


        HistoryRowItem model = rowItems.get(position);



        if (holder.getItemViewType() == HistoryRowItem.TYPE_HEADER){
            HeaderViewHolder headerViewHolder = (HeaderViewHolder) holder;
            headerViewHolder.tvDateHeader.setText(model.getDateHeader());
        }
        else {

            ItemViewHolder itemViewHolder = (ItemViewHolder) holder;


            itemViewHolder.tvHistoryClientName.setText(model.getOrderModel().getClientName());
            itemViewHolder.tvHistoryArea.setText("area: " + model.getOrderModel().getArea());

            if (model.getOrderModel().getClientName() != null && !model.getOrderModel().getClientName().isEmpty()) {
                String firstLetter = model.getOrderModel().getClientName().substring(0, 1).toUpperCase();
                itemViewHolder.tvAvatarLetter.setText(firstLetter);
            } else {
                itemViewHolder.tvAvatarLetter.setText("-");
            }








            if (model.getOrderModel().getOrderItem() != null) {
                itemViewHolder.tvHistoryItemCount.setText(model.getOrderModel().getOrderItem().size() + " Items");
            } else {
                itemViewHolder.tvHistoryItemCount.setText("0 Items");
            }






            try {
                long timestamp = model.getOrderModel().getTimestamp();
                SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.US);
                String timeStr = timeFormat.format(new Date(timestamp));
                itemViewHolder.tvHistoryTime.setText(timeStr);
            } catch (Exception e) {
                itemViewHolder.tvHistoryTime.setText("--:--");
            }






            itemViewHolder.tvHistoryTotalAmount.setText(String.format(Locale.US, "৳ %.2f", model.getOrderModel().getTotalAmount()));


            if (model.getOrderModel().getStatus() != null && model.getOrderModel().getStatus().equalsIgnoreCase("PENDING")) {
                itemViewHolder.tvHistoryStatusBadge.setText("PENDING");
                itemViewHolder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg);
                itemViewHolder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF8E1")));
                itemViewHolder.tvAvatarLetter.setTextColor(Color.parseColor("#FFA000"));

            } else if (model.getOrderModel().getStatus() != null && model.getOrderModel().getStatus().equalsIgnoreCase("APPROVED")) {
                itemViewHolder.tvHistoryStatusBadge.setText("APPROVED");
                itemViewHolder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg_2);
                itemViewHolder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0F2F1")));
                itemViewHolder.tvAvatarLetter.setTextColor(Color.parseColor("#1493A5"));
            } else {
                itemViewHolder.tvHistoryStatusBadge.setText("CANCELLED");
                itemViewHolder.tvHistoryStatusBadge.setBackgroundResource(R.drawable.shape_status_bg_3);
                itemViewHolder.viewAvatarBg.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
                itemViewHolder.tvAvatarLetter.setTextColor(Color.parseColor("#C62828"));
            }







            itemViewHolder.itemView.setOnClickListener(v -> {
                if (clickListener != null) clickListener.onOrderClick(model.getOrderModel());
            });









            holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showActionBottomSheet(v.getContext(),model,holder);

                    return true;
                }
            });







            // load role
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












        }




















    }









    private void showActionBottomSheet(Context context, HistoryRowItem model, RecyclerView.ViewHolder holder) {
        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.tour_plan_long_click_sheet, null);
        bottomSheetDialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tvBottomSheetTitle);
        LinearLayout bsViewDetails = view.findViewById(R.id.bsViewDetails);
        LinearLayout bsEdit = view.findViewById(R.id.bsEdit);
        LinearLayout bsComplete = view.findViewById(R.id.bsComplete);
        bsComplete.setVisibility(View.GONE);
        LinearLayout bsShare = view.findViewById(R.id.bsShare);
        LinearLayout bsDelete = view.findViewById(R.id.bsDelete);
        TextView lo_mark = view.findViewById(R.id.lo_mark);
        TextView edit_text = view.findViewById(R.id.edit_text);
        TextView delete_text = view.findViewById(R.id.delete_text);



        tvTitle.setText("History: " + model.getOrderModel().getClientName());
        edit_text.setText("Edit History");
        delete_text.setText("Delete History");




        // go to view history details
        bsViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                if (clickListener != null) clickListener.onOrderClick(model.getOrderModel());

            }
        });



        // go to history edit activity
        bsEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();

                if (!"mr".equals(role)){
                    bottomSheetDialog.dismiss();
                    Toast.makeText(context, "Edit for MPO", Toast.LENGTH_SHORT).show();
                    return;
                }


                if ("APPROVED".equalsIgnoreCase(model.getOrderModel().getStatus()) || "CANCELLED".equalsIgnoreCase(model.getOrderModel().getStatus())){
                    bottomSheetDialog.dismiss();
                    Toast.makeText(context, "History is already " + model.getOrderModel().getStatus(), Toast.LENGTH_SHORT).show();
                    return;
                }



                Intent intent = new Intent(context, NewOrderActivity.class);
                intent.putExtra("orderHistory",model.getOrderModel());
                context.startActivity(intent);


            }
        });










        bsShare.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            OrderHistoryModel order = model.getOrderModel();
            if (order != null) {
                StringBuilder itemsText = new StringBuilder();
                if (order.getOrderItem() != null) {
                    for (OrderItem item : order.getOrderItem()) {
                        itemsText.append("• ").append(item.getProductName()).append(" (Qty: ").append(item.getQuantity()).append(")\n");
                    }
                }

                String shareMessage = "📦 *Medics Bio Care - Order Details*\n\n" +
                        "👤 *Client:* " + order.getClientName() + " (" + order.getClientType() + ")\n" +
                        "📍 *Area:* " + order.getArea() + "\n" +
                        "📝 *Products:* \n" + itemsText.toString() +
                        "💰 *Total Amount:* ৳" + String.format(Locale.US, "%.2f", order.getTotalAmount()) + "\n" +
                        "📊 *Status:* " + order.getStatus() + "\n\n" +
                        "📥 Sent via Medics Bio Care App";

                android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareMessage);
                context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Order Info via:"));
            }
        });













        bsDelete.setOnClickListener(v -> {

            if (!"mr".equals(role)){
                bottomSheetDialog.dismiss();
                Toast.makeText(context, "Edit for MPO", Toast.LENGTH_SHORT).show();
                return;
            }




            if ("APPROVED".equalsIgnoreCase(model.getOrderModel().getStatus()) || "CANCELLED".equalsIgnoreCase(model.getOrderModel().getStatus())){
                bottomSheetDialog.dismiss();
                Toast.makeText(context, "History is already " + model.getOrderModel().getStatus(), Toast.LENGTH_SHORT).show();
                return;
            }



            bottomSheetDialog.dismiss();
            OrderHistoryModel order = model.getOrderModel();

            if (order != null) {
                new androidx.appcompat.app.AlertDialog.Builder(context)
                        .setTitle("Delete Order History?")
                        .setMessage("Are you sure you want to delete the order for " + order.getClientName() + "? This cannot be undone.")
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setCancelable(true)
                        .setPositiveButton("Yes, Delete", (dialogInterface, i) -> {

                            android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(context);
                            progressDialog.setMessage("Deleting order...");
                            progressDialog.setCancelable(false);
                            progressDialog.show();


                            com.google.firebase.database.FirebaseDatabase.getInstance().getReference("Orders")
                                    .child(order.getUserId())
                                    .child(model.getOrderModel().getOrderDate())
                                    .child(order.getOrderId())
                                    .removeValue()
                                    .addOnSuccessListener(unused -> {
                                        progressDialog.dismiss();
                                        Toast.makeText(context, "🗑️ Order deleted successfully", Toast.LENGTH_SHORT).show();

                                        int currentPos = holder.getAdapterPosition();
                                        if (currentPos != RecyclerView.NO_POSITION && currentPos < rowItems.size()) {
                                            rowItems.remove(currentPos);
                                            notifyItemRemoved(currentPos);
                                            notifyItemRangeChanged(currentPos, rowItems.size());
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        progressDialog.dismiss();
                                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        })
                        .setNegativeButton("Cancel", (dialogInterface, i) -> dialogInterface.dismiss())
                        .show();
            }
        });







        bottomSheetDialog.show();
    }





























    @Override
    public int getItemCount() {
        return rowItems.size();
    }





    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDateHeader;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDateHeader = itemView.findViewById(R.id.tvDateHeader);
        }
    }




    static class ItemViewHolder extends RecyclerView.ViewHolder {
        View viewAvatarBg;
        TextView tvAvatarLetter, tvHistoryClientName, tvHistoryArea, tvHistoryItemCount, tvHistoryTime, tvHistoryTotalAmount, tvHistoryStatusBadge;

        public ItemViewHolder(@NonNull View itemView) {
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
