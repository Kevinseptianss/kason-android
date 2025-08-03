package com.kason.pos.admin.activiy;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.json.JsonStockInID;
import com.kason.pos.utility.KSFnc;

public class InventoryPurchaseViewImageActivity extends AppCompatActivity {

    String sPurchaseSelected;
    ImageView ivReceipt;
    ImageView ivBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_purchase_view_image);

        ivReceipt = findViewById(R.id.ivReceipt);
        ivBack = findViewById(R.id.imageView18);
        Bundle getItemName = getIntent().getExtras();
        sPurchaseSelected = getItemName.getString("com.kason.pos:sSelectedPurchase");

        try {

            Gson gson = new Gson();
            KSFnc ksFileRW = new KSFnc();
            String sFileDat3ks = ksFileRW.ReadFile(getApplicationContext(), "dat8.ks");
            String[] sLine = sFileDat3ks.split("\n");

            for (int i = 0; i < sLine.length; i++) {
                JsonStockInID jsonStockInID = gson.fromJson(sLine[i], JsonStockInID.class);
                if (jsonStockInID.stocktype.equals("stockin")) {
                    if (jsonStockInID.stockid.equals(sPurchaseSelected)) {
                        if (!jsonStockInID.stockreceipt.isEmpty()) {
                            byte[] decodedString = Base64.decode(jsonStockInID.stockreceipt, Base64.DEFAULT);
                            Bitmap imgProduct = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                            Drawable imgProduct2 = new BitmapDrawable(getResources(), imgProduct);
                            ivReceipt.setImageDrawable(imgProduct2);
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}