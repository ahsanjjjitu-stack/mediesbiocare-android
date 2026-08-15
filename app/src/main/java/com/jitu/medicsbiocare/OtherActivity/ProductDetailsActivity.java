package com.jitu.medicsbiocare.OtherActivity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.jitu.medicsbiocare.Model_Pack.Product;
import com.jitu.medicsbiocare.R;

import java.io.Serializable;

public class ProductDetailsActivity extends AppCompatActivity {

    private ImageView back_btn, share_btn, product_image;

    private TextView product_name, product_subtitle,
            product_description, product_type,
            category_txt, brand_txt,key_1,key_2,key_3,key_4;

    private MaterialButton contact_btn;

    private Product model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_details);


        initViews();
        model = (Product) getIntent().getSerializableExtra("product");


        if(model != null){

            setData();

        }



        back_btn.setOnClickListener(v -> onBackPressed());




        // share

        share_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (model != null) {
                    String shareMessage = "Check out this product on Medics Bio Care:\n\n" +
                            "📦 *Name:* " + model.getTitle() + " (" + model.getSubtitle() + ")\n" +
                            "🔬 *Type:* " + model.getType() + "\n\n" +
                            "📝 *Description:* " + model.getDescription() + "\n\n" +
                            "📥 Download our app to order now!";

                    shareProduct(ProductDetailsActivity.this, shareMessage);
                }
            }
        });





    }




    private void initViews(){

        back_btn = findViewById(R.id.back_btn);
        share_btn = findViewById(R.id.fav_btn);

        product_image = findViewById(R.id.product_image);

        product_name = findViewById(R.id.product_name);
        product_subtitle = findViewById(R.id.product_subtitle);
        product_description = findViewById(R.id.product_description);

        product_type = findViewById(R.id.product_type);

        category_txt = findViewById(R.id.category_txt);
        brand_txt = findViewById(R.id.brand_txt);

        key_1 = findViewById(R.id.key_1);
        key_2 = findViewById(R.id.key_2);
        key_3 = findViewById(R.id.key_3);
        key_4 = findViewById(R.id.key_4);


        contact_btn = findViewById(R.id.contact_btn);

    }






    private void setData(){


        product_name.setText(model.getTitle());

        product_subtitle.setText(model.getSubtitle());

        product_description.setText(model.getDescription());

        product_type.setText(model.getType());

        category_txt.setText(model.getType());

        brand_txt.setText(model.getTitle());

        key_1.setText("• " + model.getKey_benefits().getKey_1());
        key_2.setText("• " + model.getKey_benefits().getKey_2());
        key_3.setText("• " + model.getKey_benefits().getKey_3());
        key_4.setText("• " + model.getKey_benefits().getKey_4());





if (model.getImage_url() != null) {
    Glide.with(this)
            .load(model.getImage_url())
            .into(product_image);
}



    }





    private void shareProduct(Context context, String message) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Medics Bio Care Product");
        shareIntent.putExtra(Intent.EXTRA_TEXT, message);


        context.startActivity(Intent.createChooser(shareIntent, "Share product via:"));
    }






}