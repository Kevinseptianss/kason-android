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
import android.widget.ListView;
import android.widget.TextView;

import com.google.gson.Gson;
import com.kason.pos.R;
import com.kason.pos.admin.adapter.AdapterTracking;
import com.kason.pos.json.JsonDataArray;
import com.kason.pos.json.JsonItems;
import com.kason.pos.json.JsonStockInID;
import com.kason.pos.json.JsonStockItem;
import com.kason.pos.json.JsonTransaction;
import com.kason.pos.utility.KSFnc;

import java.util.ArrayList;

public class InventoryTrackingActivity extends AppCompatActivity {

    TextView tvItemName;
    TextView tvPrice;
    TextView tvStock;
    TextView tvNIProduct;
    ImageView ivProduct;
    ImageView ivBack;
    TextView tvAll;
    TextView tvPurchase;
    TextView tvSales;
    ListView lvList;
    Gson gson;
    KSFnc ksFnc;
    String sIDItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory_tracking);

        ksFnc = new KSFnc();
        gson = new Gson();
        tvItemName = findViewById(R.id.tvItemName);
        tvPrice = findViewById(R.id.tvPrice);
        tvStock = findViewById(R.id.tvStock);
        tvNIProduct = findViewById(R.id.tvNIProduct);
        ivProduct = findViewById(R.id.ivProduct);
        ivBack = findViewById(R.id.ivBack);
        tvAll = findViewById(R.id.tvAll);
        tvPurchase = findViewById(R.id.tvPurchase);
        tvSales = findViewById(R.id.tvSales);
        lvList = findViewById(R.id.lvList);

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        Bundle bundle = getIntent().getExtras();
        sIDItem = bundle.getString("com.kason.pos:sIDItem");

        JsonDataArray jsonDataArray = gson.fromJson(ksFnc.ReadFile(getApplicationContext(), "items.ks"), JsonDataArray.class);
        for (int i = 0; i < jsonDataArray.data.length; i++) {
            JsonItems jsonItems = gson.fromJson(jsonDataArray.data[i], JsonItems.class);
            if (jsonItems.id.equals(sIDItem)) {
                tvItemName.setText(jsonItems.name);
                tvPrice.setText(ksFnc.MakeIDR(jsonItems.price));
                tvStock.setText(jsonItems.stocks + " " + jsonItems.unitmeasure);
            }
        }

        ksFnc.SetAdapterTracking(getApplicationContext(), this, lvList, sIDItem);

    }


}