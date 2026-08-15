package com.jitu.medicsbiocare.Adapter_Pack;

import static java.security.AccessController.getContext;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.jitu.medicsbiocare.Model_Pack.DoctorVisitModel;
import com.jitu.medicsbiocare.OtherActivity.DoctorVisitingActivity;
import com.jitu.medicsbiocare.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SubmittedDoctorAdapter  extends RecyclerView.Adapter<SubmittedDoctorAdapter.SubmittedViewHolder>{

    private final List<DoctorVisitModel> submittedList;
    private final Context context;
    String role;



    public SubmittedDoctorAdapter(List<DoctorVisitModel> submittedList, Context context) {
        this.submittedList = submittedList;
        this.context = context;
    }



    @NonNull
    @Override
    public SubmittedDoctorAdapter.SubmittedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reporting_submitted_row, parent, false);
        return new SubmittedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubmittedDoctorAdapter.SubmittedViewHolder holder, int position) {

        DoctorVisitModel model = submittedList.get(position);

        holder.tvSubDocName.setText(model.getDoctorName());
        holder.tvSubHospital.setText(model.getHospitalName() + " (" + model.getArea() + ")");
        holder.tvSubVisitTime.setText(model.getVisitTime());


        String status = model.getStatus();
        holder.tvSubStatus.setText(status);
        if ("Unchecked".equalsIgnoreCase(status)) {
            holder.tvSubStatus.setBackgroundColor(Color.parseColor("#FFA000"));
            holder.tvSubStatus.setBackgroundResource(R.drawable.shape_status_bg);
        } else {
            holder.tvSubStatus.setBackgroundColor(Color.parseColor("#1493A5"));
            holder.tvSubStatus.setBackgroundResource(R.drawable.shape_status_bg_2);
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




        holder.tvSubStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("Unchecked".equals(model.getStatus())){

                    if ("manager".equals(role)){
                        openDialogStatus(model,context);
                    }

                }
            }
        });













        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {

                openBottomSheet(context,model);

                return true;
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDetailsBottomSheet(context,model);
            }
        });





        
    }








    private void openDialogStatus(DoctorVisitModel model, Context context) {

        if (model == null) {
            Toast.makeText(context, "Model data is null!", Toast.LENGTH_SHORT).show();
            return;
        }

        String uId = model.getUserId();
        String dKey = model.getDateKey();
        String pKey = model.getPlanKey();

        Log.d("DEBUG_TAG", "userId: " + uId + " | dateKey: " + dKey + " | planKey: " + pKey);

        if (uId == null || uId.isEmpty() || dKey == null || dKey.isEmpty() || pKey == null || pKey.isEmpty()) {
            Toast.makeText(context, "Error: Missing critical data (ID, Date or Plan Key)!", Toast.LENGTH_LONG).show();
            return;
        }

        new MaterialAlertDialogBuilder(context)
                .setTitle("Change Visit Status")
                .setMessage("Are you sure you want to mark " + model.getDoctorName() + "'s visit report as Checked?")
                .setPositiveButton("Checked", (dialog, which) -> {

                    FirebaseDatabase.getInstance().getReference("DoctorVisits")
                            .child(uId)
                            .child(dKey)
                            .child(pKey)
                            .child("status")
                            .setValue("Checked")
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()){
                                        Toast.makeText(context, "Status Updated Successfully!", Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(context, "Update Failed!", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });

                })
                .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                .show();
    }













    @Override
    public int getItemCount() {
        return submittedList.size();
    }

    public class SubmittedViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubDocName, tvSubHospital, tvSubVisitTime, tvSubStatus, tvSubProducts;
        public SubmittedViewHolder(@NonNull View itemView) {
            super(itemView);

            tvSubDocName = itemView.findViewById(R.id.tvSubDocName);
            tvSubHospital = itemView.findViewById(R.id.tvSubHospital);
            tvSubVisitTime = itemView.findViewById(R.id.tvSubVisitTime);
            tvSubStatus = itemView.findViewById(R.id.tvSubStatus);
            tvSubProducts = itemView.findViewById(R.id.tvSubProducts);

        }
    }







    private void openBottomSheet(Context context, DoctorVisitModel model){

        com.google.android.material.bottomsheet.BottomSheetDialog bottomSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);


        View bottomSheetView = LayoutInflater.from(context).inflate(R.layout.layout_submitted_item_bottom_sheet, null);
        bottomSheetDialog.setContentView(bottomSheetView);


        TextView tvBsDocName = bottomSheetView.findViewById(R.id.tvBsDocName);
        TextView tvBsHospitalName = bottomSheetView.findViewById(R.id.tvBsHospitalName);
        LinearLayout bsViewDetails = bottomSheetView.findViewById(R.id.bsViewDetails);
        LinearLayout bsEditReport = bottomSheetView.findViewById(R.id.bsEditReport);
        LinearLayout bsShareReport = bottomSheetView.findViewById(R.id.bsShareReport);


        tvBsDocName.setText(model.getDoctorName());
        tvBsHospitalName.setText(model.getHospitalName());


        //  open details bottom sheet
        bsViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
                openDetailsBottomSheet(context,model);
            }

        });



        // go to edit activity
        bsEditReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if ("mr".equals(role)){
                    if ("Unchecked".equals(model.getStatus())){
                        Intent intent = new Intent(context, DoctorVisitingActivity.class);
                        intent.putExtra("doctorModel",model);
                        context.startActivity(intent);
                        bottomSheetDialog.dismiss();
                    }
                    else {
                        bottomSheetDialog.dismiss();
                        Toast.makeText(context, "Already " + model.getStatus(), Toast.LENGTH_SHORT).show();
                    }
                }
                else {
                    bottomSheetDialog.dismiss();
                    Toast.makeText(context, "Edit for only MPO", Toast.LENGTH_SHORT).show();
                }
            }
        });








        // share item
        bsShareReport.setOnClickListener(v1 -> {
            bottomSheetDialog.dismiss();

            StringBuilder promoProducts = new StringBuilder();
            if (model.getProductsPromoted() != null) {
                java.util.List<String> activePromo = new java.util.ArrayList<>();
                for (Map.Entry<String, Boolean> entry : model.getProductsPromoted().entrySet()) {
                    if (entry.getValue()) activePromo.add(entry.getKey());
                }
                if (!activePromo.isEmpty()) {
                    promoProducts.append(android.text.TextUtils.join(", ", activePromo));
                } else {
                    promoProducts.append("None");
                }
            } else {
                promoProducts.append("None");
            }

            StringBuilder givenSamples = new StringBuilder();
            if (model.getSamplesGiven() != null) {
                java.util.List<String> activeSamples = new java.util.ArrayList<>();
                for (Map.Entry<String, Boolean> entry : model.getSamplesGiven().entrySet()) {
                    if (entry.getValue()) activeSamples.add(entry.getKey());
                }
                if (!activeSamples.isEmpty()) {
                    givenSamples.append(android.text.TextUtils.join(", ", activeSamples));
                } else {
                    givenSamples.append("None");
                }
            } else {
                givenSamples.append("None");
            }

            String remarks = (model.getDoctorRemarks() != null && !model.getDoctorRemarks().isEmpty())
                    ? model.getDoctorRemarks() : "No remarks added.";

            String shareBody = "📊 *Medics Biocare - Doctor Visit Report*\n" +
                    "-----------------------------------------\n" +
                    "🩺 *Doctor:* " + model.getDoctorName() + "\n" +
                    "🏥 *Hospital:* " + model.getHospitalName() + " (" + model.getArea() + ")\n" +
                    "🕒 *Visit Time:* " + model.getVisitTime() + "\n" +
                    "👥 *Accompanied By:* " + model.getAccompaniedBy() + "\n" +
                    "💊 *Promoted Items:* " + promoProducts.toString() + "\n" +
                    "🎁 *Samples Given:* " + givenSamples.toString() + "\n" +
                    "📝 *Doctor's Remarks:* " + remarks + "\n" +
                    "⏳ *Status:* " + model.getStatus() + "\n" +
                    "-----------------------------------------\n" +
                    "Submitted via MedicsBiocare App";

            android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, shareBody);

            context.startActivity(android.content.Intent.createChooser(shareIntent, "Share Report via"));
        });





        bottomSheetDialog.show();

    }












    private void openDetailsBottomSheet(Context context, DoctorVisitModel model) {

        com.google.android.material.bottomsheet.BottomSheetDialog detailSheetDialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(context);

        View detailView = LayoutInflater.from(context).inflate(R.layout.layout_visit_full_details_bottom_sheet, null);
        detailSheetDialog.setContentView(detailView);

        TextView tvDetailsDocName = detailView.findViewById(R.id.tvDetailsDocName);
        TextView tvDetailsHospital = detailView.findViewById(R.id.tvDetailsHospital);
        TextView tvDetailsTime = detailView.findViewById(R.id.tvDetailsTime);
        TextView tvDetailsWith = detailView.findViewById(R.id.tvDetailsWith);
        TextView tvDetailsStatus = detailView.findViewById(R.id.tvDetailsStatus);
        TextView tvDetailsProducts = detailView.findViewById(R.id.tvDetailsProducts);
        TextView tvDetailsSamples = detailView.findViewById(R.id.tvDetailsSamples);
        TextView tvDetailsRemarks = detailView.findViewById(R.id.tvDetailsRemarks);



        tvDetailsDocName.setText(model.getDoctorName());
        tvDetailsHospital.setText(model.getHospitalName() + " (" + model.getArea() + ")");
        tvDetailsTime.setText("🕒 Visit Time: " + model.getVisitTime());
        tvDetailsWith.setText("👥 Accompanied By: " + model.getAccompaniedBy());
        tvDetailsStatus.setText("⏳ Status: " + model.getStatus());



        if (model.getDoctorRemarks() != null && !model.getDoctorRemarks().isEmpty()) {
            tvDetailsRemarks.setText(model.getDoctorRemarks());
        } else {
            tvDetailsRemarks.setText("No remarks added.");
        }




        StringBuilder promoBuilder = new StringBuilder();

        if (model.getProductsPromoted() != null){

            List<String> promoList = new ArrayList<>();

            for (Map.Entry<String,Boolean> entry : model.getProductsPromoted().entrySet()){

                if (entry.getValue()){
                    promoList.add(entry.getKey());
                }

            }

            if (!promoList.isEmpty()){
                promoBuilder.append(android.text.TextUtils.join(", ", promoList));
            }
            else {
                promoBuilder.append("No items promoted.");
            }

        }


        tvDetailsProducts.setText(promoBuilder.toString());





        StringBuilder sampleBuilder = new StringBuilder();
        if (model.getSamplesGiven() != null){
            List<String> sampleList = new ArrayList<>();

            for (Map.Entry<String,Boolean> entry : model.getSamplesGiven().entrySet()){
                if (entry.getValue()) {
                    sampleList.add(entry.getKey());
                }
            }

            if (!sampleList.isEmpty()){
                sampleBuilder.append(android.text.TextUtils.join(", ", sampleList));
            }

        }


        tvDetailsSamples.setText(sampleBuilder.toString());




        detailSheetDialog.show();



    }











}
