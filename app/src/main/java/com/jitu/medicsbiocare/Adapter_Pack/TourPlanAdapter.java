package com.jitu.medicsbiocare.Adapter_Pack;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.TourPlanModel;
import com.jitu.medicsbiocare.OtherActivity.TourPlanEditActivity;
import com.jitu.medicsbiocare.R;

import java.util.ArrayList;
import java.util.List;

public class TourPlanAdapter extends RecyclerView.Adapter<TourPlanAdapter.TourViewHolder> {

    private List<TourPlanModel> tourList = new ArrayList<>();
    String role;

    public void setTourList(List<TourPlanModel> newList) {
        if (newList != null) {
            this.tourList = newList;
            notifyDataSetChanged();
        }
    }



    @NonNull
    @Override
    public TourViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.tour_plan_item, parent, false);
        return new TourViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TourViewHolder holder, int position) {
        TourPlanModel model = tourList.get(holder.getAdapterPosition());


        holder.tvGroupDate.setText(model.getTour_date());
        holder.tvTimeSession.setText(model.getTour_time() + " • " + model.getVisitType());
        holder.tvDocName.setText(model.getDoctorName());
        holder.tvHospName.setText(model.getHospitalName());
        holder.tvLocationArea.setText(model.getArea());
        holder.tvStatusTag.setText(model.getStatus());

        if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("PENDING") ||
                model.getStatus().equalsIgnoreCase("COMPLETED")) {
            holder.vStatusLine.setBackgroundColor(Color.parseColor("#FFA000"));
            holder.tvStatusTag.setBackgroundResource(R.drawable.shape_status_bg);
        }

        else if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED")){
            holder.tvStatusTag.setBackgroundColor(Color.parseColor("#1493A5"));
            holder.vStatusLine.setBackgroundColor(Color.parseColor("#1493A5"));
            holder.tvStatusTag.setBackgroundResource(R.drawable.shape_status_bg_2);
        }
        else {
            holder.tvStatusTag.setBackgroundColor(Color.parseColor("#D32F2F"));
            holder.vStatusLine.setBackgroundColor(Color.parseColor("#D32F2F"));
            holder.tvStatusTag.setBackgroundResource(R.drawable.shape_status_bg_3);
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





        holder.tvStatusTag.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("manager".equals(role)){



                    int currentPosition = holder.getAdapterPosition();

                    if (currentPosition != RecyclerView.NO_POSITION){
                        TourPlanModel clickModel = tourList.get(currentPosition);

                        if (clickModel.getStatus() != null && clickModel.getStatus().equalsIgnoreCase("PENDING") ||
                                clickModel.getStatus().equalsIgnoreCase("COMPLETED")) {
                            openApproveDialog(v.getContext(), clickModel,holder.tvStatusTag, holder.vStatusLine);
                        }

                    }


                }
            }

        });




        holder.itemCard_tour_plan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION){
                    TourPlanModel model1 = tourList.get(currentPosition);
                    openDetailsDialog(v.getContext(),model1);
                }
            }
        });












        holder.itemCard_tour_plan.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != RecyclerView.NO_POSITION){
                    TourPlanModel model1 = tourList.get(currentPosition);
                    showActionBottomSheet(v.getContext(),model1,holder);
                }

                return true;
            }
        });

















    }







    private void openApproveDialog(Context context, TourPlanModel model, TextView tvStatusTag, View vStatusLine) {

        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Tour Plan Action");
        builder.setMessage("Do you want to Approve or Reject this tour plan for " + model.getDoctorName() + "?");

        builder.setPositiveButton("APPROVE", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                updateFirebaseStatus(context, model, "APPROVED",tvStatusTag,vStatusLine);
            }
        });

        builder.setNegativeButton("REJECT", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                updateFirebaseStatus(context, model, "REJECTED", tvStatusTag, vStatusLine);
            }
        });

        builder.setNeutralButton("CANCEL", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int i) {
                dialog.dismiss();
            }
        });

        AlertDialog dialog = builder.create();
        dialog.show();
    }







    private void updateFirebaseStatus(Context context, TourPlanModel model, String status, TextView tvStatusTag, View vStatusLine){


        FirebaseDatabase.getInstance().getReference("TourPlans").child(model.getUserId())
                .child(model.getTour_date()).child(model.getPlanKey())
                .child("status").setValue(status).addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {

                        if (task.isSuccessful()){

                            if ("APPROVED".equals(status)){
                                showSuccessToast(context,"Approved");

                            }
                            else {
                                showSuccessToastP(context,"Rejected");

                            }


                        }

                    }
                });




    }







    private void showSuccessToast(Context context, String message) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View layout = inflater.inflate(R.layout.toast_design, null);

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 150);
        toast.setView(layout);

        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(toast::show);
        } else {
            toast.show();
        }
    }





    private void showSuccessToastP(Context context, String message) {
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        View layout = inflater.inflate(R.layout.toast_design, null);

        TextView text = layout.findViewById(R.id.toast_text);
        text.setText(message);

        Toast toast = new Toast(context);
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, 0, 150);
        toast.setView(layout);

        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(toast::show);
        } else {
            toast.show();
        }
    }




















    private void showActionBottomSheet(Context context, TourPlanModel model, TourViewHolder holder) {
        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.tour_plan_long_click_sheet, null);
        bottomSheetDialog.setContentView(view);

        TextView tvTitle = view.findViewById(R.id.tvBottomSheetTitle);
        LinearLayout bsViewDetails = view.findViewById(R.id.bsViewDetails);
        LinearLayout bsEdit = view.findViewById(R.id.bsEdit);
        LinearLayout bsComplete = view.findViewById(R.id.bsComplete);
        LinearLayout bsShare = view.findViewById(R.id.bsShare);
        LinearLayout bsDelete = view.findViewById(R.id.bsDelete);
        TextView lo_mark = view.findViewById(R.id.lo_mark);




        tvTitle.setText("Plan for: " + model.getDoctorName());

        if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("PENDING")){
            lo_mark.setText("Mark as Completed");
        }
        else {
            lo_mark.setText("Mark as Pending");
        }






        // go to details bottom sheet
        bsViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                openDetailsDialog(context,model);
            }
        });







        // go to edit tour
        bsEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("mr".equals(role)) {

                    if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED") ||
                            model.getStatus().equalsIgnoreCase("REJECTED")) {
                        bottomSheetDialog.dismiss();
                        Toast.makeText(context, "Tour Plan is already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    bottomSheetDialog.dismiss();
                    Intent intent = new Intent(context, TourPlanEditActivity.class);
                    intent.putExtra("model", model);
                    context.startActivity(intent);
                }
                else {
                    bottomSheetDialog.dismiss();
                    Toast.makeText(context, "Edit for MPO", Toast.LENGTH_SHORT).show();
                }
            }
        });








        // mark as complete code
        bsComplete.setOnClickListener(v -> {

            if (!"mr".equals(role)){
                bottomSheetDialog.dismiss();
                Toast.makeText(context, "Edit for MPO", Toast.LENGTH_SHORT).show();
                return;
            }


            bottomSheetDialog.dismiss();

            if (model != null && model.getUserId() != null && model.getTour_date() != null && model.getPlanKey() != null) {



                String status;

                if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("PENDING")){
                    status = "COMPLETED";
                }
                else if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED")
                || model.getStatus().equalsIgnoreCase("REJECTED")){
                    bottomSheetDialog.dismiss();
                    Toast.makeText(context, "🎉 Tour Plan is already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                    return;
                }
                else {
                    status = "PENDING";
                }




                com.google.firebase.database.FirebaseDatabase.getInstance().getReference("TourPlans")
                        .child(model.getUserId())
                        .child(model.getTour_date())
                        .child(model.getPlanKey())
                        .child("status")
                        .setValue(status)
                        .addOnSuccessListener(unused -> {

                            Toast.makeText(context, "🎉 Tour Plan Marked as " + status, Toast.LENGTH_SHORT).show();


                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });

            } else {
                Toast.makeText(context, "Something went wrong! Data missing.", Toast.LENGTH_SHORT).show();
            }
        });









        // go to share
        bsShare.setOnClickListener(v -> {


            bottomSheetDialog.dismiss();

            if (model != null) {
                String shareMessage = "📌 *Medics Bio Care - Tour Plan Details*\n\n" +
                        "👤 *Doctor:* " + model.getDoctorName() + "\n" +
                        "🏥 *Hospital:* " + model.getHospitalName() + "\n" +
                        "📍 *Area:* " + model.getArea() + "\n" +
                        "📅 *Date:* " + model.getTour_date() + "\n" +
                        "🕒 *Time/Session:* " + model.getTour_time() + " (" + model.getVisitType() + ")\n\n" +
                        "📊 *Status:* " + model.getStatus() + "\n\n" +
                        "📥 Sent via Medics Bio Care App";

                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Tour Plan Details");
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);


                context.startActivity(Intent.createChooser(shareIntent, "Share Tour Plan via:"));
            } else {
                Toast.makeText(context, "No data available to share!", Toast.LENGTH_SHORT).show();
            }
        });









        // delete button ok
        bsDelete.setOnClickListener(v -> {

            if (!"mr".equals(role)){
                bottomSheetDialog.dismiss();
                Toast.makeText(context, "Delete for MPO", Toast.LENGTH_SHORT).show();
                return;
            }


            bottomSheetDialog.dismiss();

            if (model != null && model.getUserId() != null && model.getTour_date() != null && model.getPlanKey() != null) {

                new AlertDialog.Builder(context)
                        .setTitle("Delete Tour Plan?")
                        .setMessage("Are you sure you want to delete the tour plan for " + model.getDoctorName() + "? This action cannot be undone.")
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .setCancelable(true)

                        .setPositiveButton("Yes, Delete", (dialogInterface, i) -> {

                            if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED")
                            || model.getStatus().equalsIgnoreCase("REJECTED")){
                                Toast.makeText(context, "Plan already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                                return;
                            }

                            FirebaseDatabase.getInstance().getReference("TourPlans")
                                    .child(model.getUserId())
                                    .child(model.getTour_date())
                                    .child(model.getPlanKey())
                                    .removeValue()
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(context, "🗑️ Tour plan deleted successfully", Toast.LENGTH_SHORT).show();
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                    });
                        })

                        .setNegativeButton("Cancel", (dialogInterface, i) -> {
                            dialogInterface.dismiss();
                        })
                        .show();

            } else {
                Toast.makeText(context, "Cannot delete! Missing reference key.", Toast.LENGTH_SHORT).show();
            }
        });












        bottomSheetDialog.show();
    }











    private void openDetailsDialog(Context context, TourPlanModel model){


        com.google.android.material.bottomsheet.BottomSheetDialog detailsDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);

        View view = LayoutInflater.from(context).inflate(R.layout.layout_tour_details_bottom_sheet, null);
        detailsDialog.setContentView(view);

        TextView detDoctorName = view.findViewById(R.id.detDoctorName);
        TextView detHospitalName = view.findViewById(R.id.detHospitalName);
        TextView detDateTime = view.findViewById(R.id.detDateTime);
        TextView detVisitType = view.findViewById(R.id.detVisitType);
        TextView detArea = view.findViewById(R.id.detArea);
        TextView detStatus = view.findViewById(R.id.detStatus);
        com.google.android.material.button.MaterialButton btnDetClose = view.findViewById(R.id.btnDetClose);

        detDoctorName.setText(model.getDoctorName());
        detHospitalName.setText(model.getHospitalName());
        detDateTime.setText(model.getTour_date() + " • " + model.getTour_time());
        detVisitType.setText(model.getVisitType());
        detArea.setText(model.getArea());



        if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("PENDING")
        || model.getStatus().equalsIgnoreCase("COMPLETED")) {
            detStatus.setBackgroundColor(Color.parseColor("#FFA000"));
            detStatus.setBackgroundResource(R.drawable.shape_status_bg);
        }

        else if (model.getStatus() != null && model.getStatus().equalsIgnoreCase("APPROVED")){
            detStatus.setBackgroundColor(Color.parseColor("#1493A5"));
            detStatus.setBackgroundColor(Color.parseColor("#1493A5"));
            detStatus.setBackgroundResource(R.drawable.shape_status_bg_2);
        }
        else {
            detStatus.setBackgroundColor(Color.parseColor("#D32F2F"));
            detStatus.setBackgroundColor(Color.parseColor("#D32F2F"));
            detStatus.setBackgroundResource(R.drawable.shape_status_bg_3);
        }






        btnDetClose.setOnClickListener(v -> detailsDialog.dismiss());

        detailsDialog.show();






    }











    @Override
    public int getItemCount() {
        return tourList.size();
    }

    public static class TourViewHolder extends RecyclerView.ViewHolder {
        TextView tvGroupDate, tvTimeSession, tvDocName, tvHospName, tvLocationArea, tvStatusTag;
        View vStatusLine;
        private CardView itemCard_tour_plan;

        public TourViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGroupDate = itemView.findViewById(R.id.tvGroupDate);
            tvTimeSession = itemView.findViewById(R.id.tvTimeSession);
            tvDocName = itemView.findViewById(R.id.tvDocName);
            tvHospName = itemView.findViewById(R.id.tvHospName);
            tvLocationArea = itemView.findViewById(R.id.tvLocationArea);
            tvStatusTag = itemView.findViewById(R.id.tvStatusTag);
            vStatusLine = itemView.findViewById(R.id.vStatusLine);
            itemCard_tour_plan = itemView.findViewById(R.id.itemCard_tour_plan);
        }
    }
}